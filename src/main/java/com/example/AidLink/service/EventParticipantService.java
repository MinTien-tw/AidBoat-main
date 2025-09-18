// src/main/java/com/example/AidLink/service/EventParticipantService.java
package com.example.AidLink.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.example.AidLink.entity.Event;
import com.example.AidLink.entity.EventParticipant;
import com.example.AidLink.entity.ParticipantStatus;
import com.example.AidLink.exception.BlockedRejoinException; // ← 你已有的例外
import com.example.AidLink.repository.EventParticipantRepository1;
import com.example.AidLink.repository.EventRepository;

@Service
public class EventParticipantService {

	private static final long REJOIN_BLOCK_HOURS = 24L;

	private final EventParticipantRepository1 participantRepo;
	private final EventRepository eventRepo;
	private final UsersService usersService;
	private final EmailService emailService;

	// ✅ 把四個相依都注入並指派到欄位
	public EventParticipantService(
			EventParticipantRepository1 participantRepo,
			EventRepository eventRepo,
			UsersService usersService,
			EmailService emailService) {
		this.participantRepo = participantRepo;
		this.eventRepo = eventRepo;
		this.usersService = usersService;
		this.emailService = emailService;
	}

	/** 目前是否已報名（JOINED，含正式/候補） */
	public boolean isUserAlreadyJoined(Integer eventId, UUID userId) {
		return participantRepo
				.findByEventIdAndUserIdAndStatus(eventId, userId, ParticipantStatus.JOINED)
				.isPresent();
	}

	/** 正式名額人數（JOINED + waiting=false） */
	public int countJoined(Integer eventId) {
		return participantRepo.countByEventIdAndStatusAndWaiting(
				eventId, ParticipantStatus.JOINED, false);
	}

	/** 候補人數（JOINED + waiting=true） */
	public int countWaiting(Integer eventId) {
		return participantRepo.countByEventIdAndStatusAndWaiting(
				eventId, ParticipantStatus.JOINED, true);
	}

	/** 最近一次取消紀錄（用於 24h 限制） */
	private Optional<EventParticipant> findLastCancel(Integer eventId, UUID userId) {
		return Optional.ofNullable(
				participantRepo.findTop1ByEventIdAndUserIdAndStatusOrderByCanceledAtDesc(
						eventId, userId, ParticipantStatus.CANCELED));
	}

	/**
	 * 報名：
	 * 1) 已 JOINED → 擋
	 * 2) 24h 內剛取消 → 擋（丟 BlockedRejoinException，前端可顯示倒數）
	 * 3) 未滿 → 正式（waiting=false）
	 * 4) 已滿且開放候補 → 候補（waiting=true；若候補也滿 → 擋）
	 * 5) 成功後寄信（正式/候補不同內容）
	 */
	@Transactional
	public EventParticipant joinEvent(Integer eventId, UUID userId) {
		Event event = eventRepo.findById(eventId)
				.orElseThrow(() -> new RuntimeException("活動不存在"));

		// 已報名擋掉
		if (isUserAlreadyJoined(eventId, userId)) {
			throw new RuntimeException("你已報名此活動");
		}

		// 24 小時限制
		Optional<EventParticipant> lastCancelOpt = findLastCancel(eventId, userId);
		if (lastCancelOpt.isPresent() && lastCancelOpt.get().getCanceledAt() != null) {
			LocalDateTime rejoinAllowed = lastCancelOpt.get().getCanceledAt().plusHours(REJOIN_BLOCK_HOURS);
			if (LocalDateTime.now().isBefore(rejoinAllowed)) {
				long retryAfterSeconds = Duration.between(LocalDateTime.now(), rejoinAllowed).getSeconds();
				// ✅ 用你專門的例外，Controller 會回 403 & retryAfterSeconds
				throw new BlockedRejoinException("剛取消過，需等待 24 小時後才能再次報名", retryAfterSeconds);
			}
		}

		boolean toWaiting = false;
		Integer capacity = event.getEventCapacity();
		int joinedNow = countJoined(eventId);

		if (capacity != null && capacity > 0 && joinedNow >= capacity) {
			// 滿額 → 看是否開放候補
			Boolean allowWaitlist = event.getAllowWaitlist(); // 需要在 Event 加欄位
			Integer waitCap = event.getWaitlistCapacity(); // 需要在 Event 加欄位
			if (Boolean.TRUE.equals(allowWaitlist)) {
				int waitingNow = countWaiting(eventId);
				if (waitCap != null && waitCap > 0 && waitingNow >= waitCap) {
					throw new RuntimeException("名額與候補皆已滿，無法報名");
				}
				toWaiting = true;
			} else {
				throw new RuntimeException("名額已滿，未開放候補");
			}
		}

		// 建立 JOINED 紀錄
		EventParticipant ep = new EventParticipant();
		ep.setEventId(eventId);
		ep.setUserId(userId);
		ep.setParticipateTime(LocalDateTime.now());
		ep.setStatus(ParticipantStatus.JOINED);
		ep.setWaiting(toWaiting);
		ep.setCanceledAt(null);

		EventParticipant saved = participantRepo.save(ep);

		// ✅ 寄信通知（非阻斷流程；失敗就記 log）
		trySendJoinEmail(event, userId, toWaiting);

		return saved;
	}

	/**
	 * 取消：
	 * - 將 JOINED → CANCELED，並記錄 canceledAt
	 * - 若有名額空出、且有候補，提升候補隊頭變正式，並寄信通知
	 */
	@Transactional
	public void cancelEvent(Integer eventId, UUID userId) {
		EventParticipant ep = participantRepo
				.findByEventIdAndUserIdAndStatus(eventId, userId, ParticipantStatus.JOINED)
				.orElseThrow(() -> new RuntimeException("你尚未報名此活動"));

		ep.setStatus(ParticipantStatus.CANCELED);
		ep.setCanceledAt(LocalDateTime.now());
		participantRepo.save(ep);

		// 嘗試從候補補位
		promoteFromWaitlistIfPossible(eventId);
	}

	/** 若有空位，將候補第一位轉正式，並寄信通知 */
	private void promoteFromWaitlistIfPossible(Integer eventId) {
		Event event = eventRepo.findById(eventId)
				.orElse(null);
		if (event == null)
			return;

		Integer capacity = event.getEventCapacity();
		if (capacity == null || capacity <= 0)
			return; // 無上限就不需要補位

		int joinedNow = countJoined(eventId);
		if (joinedNow >= capacity)
			return; // 沒有空位

		// 找候補隊頭
		EventParticipant candidate = participantRepo.findTopByEventIdAndStatusAndWaitingOrderByParticipateTimeAsc(
				eventId, ParticipantStatus.JOINED, true);

		if (candidate == null)
			return;

		// 轉正
		candidate.setWaiting(false);
		participantRepo.save(candidate);

		// ✅ 通知候補者被轉正
		trySendPromotedEmail(event, candidate.getUserId());
	}

	/* ---------------------- 寄信小工具 ---------------------- */

	private void trySendJoinEmail(Event event, UUID userId, boolean waiting) {
		try {
			var userOpt = usersService.findUserById(userId);
			var email = userOpt.map(u -> u.getUsersDetail())
					.map(ud -> ud.getEmail())
					.orElse(null);
			var name = userOpt.map(u -> u.getUsersDetail())
					.map(ud -> ud.getFullname())
					.orElse("使用者");

			if (email == null || email.isBlank())
				return;

			String subject = waiting
					? "AidLink - 你已加入候補名單"
					: "AidLink - 報名成功通知";

			String body = waiting
					? "親愛的 " + name + "，\n\n" +
							"你已加入「" + safe(event.getEventTitle()) + "」的候補名單。\n" +
							"若有名額釋出，我們會再以郵件通知你補位成功。\n\nAidLink 團隊"
					: "親愛的 " + name + "，\n\n" +
							"你已成功報名「" + safe(event.getEventTitle()) + "」。\n" +
							"活動時間：" + safeTime(event.getEventStartDate()) + " ~ " + safeTime(event.getEventEndDate())
							+ "\n\nAidLink 團隊";

			// 你現有 EmailService 是以通用函式為主；這裡示範直接呼叫 sendWelcomeEmail
			// 也可以新增一個 sendCustomAsync(subject, body)
			emailService.sendWelcomeEmail(email, subject + "\n\n" + body); // 暫用；建議你擴充 EmailService
		} catch (Exception ignore) {
			// 不讓寄信失敗影響交易
		}
	}

	private void trySendPromotedEmail(Event event, UUID userId) {
		try {
			var userOpt = usersService.findUserById(userId);
			var email = userOpt.map(u -> u.getUsersDetail())
					.map(ud -> ud.getEmail())
					.orElse(null);
			var name = userOpt.map(u -> u.getUsersDetail())
					.map(ud -> ud.getFullname())
					.orElse("使用者");

			if (email == null || email.isBlank())
				return;

			String subject = "AidLink - 候補轉正通知";
			String body = "親愛的 " + name + "，\n\n" +
					"你在「" + safe(event.getEventTitle()) + "」的候補名單已補位成功，並成為正式參加者。\n" +
					"活動時間：" + safeTime(event.getEventStartDate()) + " ~ " + safeTime(event.getEventEndDate())
					+ "\n\nAidLink 團隊";

			emailService.sendWelcomeEmail(email, subject + "\n\n" + body); // 暫用；建議擴充 EmailService
		} catch (Exception ignore) {
		}
	}

	private void afterCommit(Runnable task) {
		if (TransactionSynchronizationManager.isSynchronizationActive()) {
			TransactionSynchronizationManager.registerSynchronization(
					new TransactionSynchronization() {
						@Override
						public void afterCommit() {
							task.run();
						}
					});
		} else {
			// 沒有交易就直接跑
			task.run();
		}
	}

	private String safe(String s) {
		return (s == null) ? "—" : s;
	}

	private String safeTime(LocalDateTime t) {
		return (t == null) ? "—" : t.toString();
	}
}
