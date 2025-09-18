// src/main/java/com/example/AidLink/service/EventService.java
package com.example.AidLink.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.AidLink.dto.event.EventDetailDTO;
import com.example.AidLink.dto.event.EventParticipantDTO;
import com.example.AidLink.dto.event.EventResponse;
import com.example.AidLink.entity.Event;
import com.example.AidLink.entity.ParticipantStatus;
import com.example.AidLink.entity.Users;
import com.example.AidLink.entity.UsersDetail;
import com.example.AidLink.repository.EventParticipantRepository1;
import com.example.AidLink.repository.EventRepository;

@Service
public class EventService {

	@Autowired
	private EventRepository eventRepo;

	@Autowired
	private EventParticipantRepository1 participantRepo;

	/* ========== CRUD ========== */

	public Event createEvent(Event event) {
		LocalDateTime now = LocalDateTime.now();
		event.setEventCreatedAt(now);
		event.setEventUpdatedAt(now);
		return eventRepo.save(event);
	}

	public List<Event> getAllEvent() {
		return eventRepo.findAll();
	}

	public Optional<Event> getById(Integer id) {
		return eventRepo.findById(id);
	}

	public Event updateEvent(Event updatedEvent, MultipartFile eventImage) {
		Event event = eventRepo.findById(updatedEvent.getEventId())
				.orElseThrow(() -> new RuntimeException("活動不存在"));

		event.setEventTitle(updatedEvent.getEventTitle());
		event.setEventDescription(updatedEvent.getEventDescription());
		event.setEventLocation(updatedEvent.getEventLocation());
		event.setEventStartDate(updatedEvent.getEventStartDate());
		event.setEventEndDate(updatedEvent.getEventEndDate());
		event.setEventCapacity(updatedEvent.getEventCapacity());
		event.setEventRegistrationStartAt(updatedEvent.getEventRegistrationStartAt());
		event.setEventRegistrationEndAt(updatedEvent.getEventRegistrationEndAt());
		event.setEventStatus(updatedEvent.getEventStatus());

		// 候補設定
		event.setAllowWaitlist(updatedEvent.getAllowWaitlist());
		event.setWaitlistCapacity(updatedEvent.getWaitlistCapacity());

		event.setEventUpdatedAt(LocalDateTime.now());

		if (eventImage != null && !eventImage.isEmpty()) {
			try {
				event.setEventImage(eventImage.getBytes());
			} catch (IOException e) {
				throw new RuntimeException("圖片上傳失敗", e);
			}
		}

		return eventRepo.save(event);
	}

	public void deleteEvent(Integer id) {
		if (!eventRepo.existsById(id)) {
			throw new RuntimeException("活動不存在");
		}
		eventRepo.deleteById(id);
	}

	/* ========== 查詢 ========== */

	public List<Event> findEvents(String keyword) {
		if (keyword != null && !keyword.trim().isEmpty()) {
			return eventRepo.findByEventTitleContainingIgnoreCase(keyword);
		}
		return eventRepo.findAll();
	}

	public Page<Event> searchByTitle(String keyword, Pageable pageable) {
		return eventRepo.findByEventTitleContainingIgnoreCase(keyword, pageable);
	}

	public Optional<Event> findByIdWithUser(Integer id) {
		return eventRepo.findByIdWithUser(id);
	}

	/**
	 * 列表用回應（/admin/event/list）
	 */
	public List<EventResponse> listForAdmin(String keyword) {
		return findEvents(keyword).stream().map(e -> {
			EventResponse r = EventResponse.fromEntity(e);

			int joined = participantRepo.countByEventIdAndStatusAndWaiting(
					e.getEventId(), ParticipantStatus.JOINED, false);
			int waiting = participantRepo.countByEventIdAndStatusAndWaiting(
					e.getEventId(), ParticipantStatus.JOINED, true);
			r.withCounts(joined, waiting);

			r.withWaitlist(e.getAllowWaitlist(), e.getWaitlistCapacity());
			return r;
		}).toList();
	}

	/**
	 * 前台單筆詳情
	 */
	public EventDetailDTO getEventDetail(Integer eventId, UUID currentUserId) {
		Event event = eventRepo.findByIdWithUser(eventId)
				.orElseThrow(() -> new RuntimeException("活動不存在"));

		Users organizer = event.getUsers();
		UsersDetail organizerDetail = (organizer != null) ? organizer.getUsersDetail() : null;

		EventDetailDTO dto = new EventDetailDTO(event, organizerDetail);

		// 使用者是否已報名（JOINED）
		boolean isJoined = currentUserId != null &&
				participantRepo.findByEventIdAndUserIdAndStatus(
						eventId, currentUserId, ParticipantStatus.JOINED).isPresent();
		dto.setJoined(isJoined);

		// 統計
		int participantCount = participantRepo.countByEventIdAndStatusAndWaiting(
				eventId, ParticipantStatus.JOINED, false);
		int waitingCount = participantRepo.countByEventIdAndStatusAndWaiting(
				eventId, ParticipantStatus.JOINED, true);
		dto.setParticipantCount(participantCount);
		dto.setWaitingCount(waitingCount);

		dto.setEventCapacity(event.getEventCapacity());
		dto.setAllowWaitlist(event.getAllowWaitlist());
		dto.setWaitlistCapacity(event.getWaitlistCapacity());

		if (event.getEventImage() != null && event.getEventImage().length > 0) {
			dto.setPhoto(Base64.getEncoder().encodeToString(event.getEventImage()));
			dto.setPhotoType("image/jpeg");
		} else {
			dto.setPhoto(null);
			dto.setPhotoType(null);
		}

		return dto;
	}

	/**
	 * 報名名單（Admin Modal 用）
	 */
	public List<EventParticipantDTO> getEventParticipants(Integer eventId) {
		return participantRepo.findParticipantDTOsByEventId(eventId);
	}
}
