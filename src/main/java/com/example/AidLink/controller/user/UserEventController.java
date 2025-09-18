package com.example.AidLink.controller.user;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import com.example.AidLink.config.JwtUtil;
import com.example.AidLink.dto.event.EventDetailDTO;
import com.example.AidLink.dto.event.EventResponse;
import com.example.AidLink.dto.event.JoinRequest;
import com.example.AidLink.entity.Event;
import com.example.AidLink.entity.Users;
import com.example.AidLink.entity.UsersDetail;
import com.example.AidLink.entity.ParticipantStatus;
import com.example.AidLink.repository.EventParticipantRepository1;
import com.example.AidLink.service.EventParticipantService;
import com.example.AidLink.service.EventService;
import com.example.AidLink.service.TokenBlacklistService;
import com.example.AidLink.service.UsersService;

import java.util.*;
import java.util.stream.Collectors;
import java.util.Base64;
import java.util.UUID;

@RestController
@RequestMapping("/user/event")
public class UserEventController {

	@Autowired
	private EventService eventService;
	@Autowired
	private EventParticipantRepository1 eventParticipantRepository;
	@Autowired
	private UsersService usersService;
	@Autowired
	private EventParticipantService eventParticipantService;
	@Autowired
	private JwtUtil jwtUtil;
	@Autowired
	private TokenBlacklistService tokenBlacklistService;

	private UUID getCurrentUserId(HttpServletRequest request) {
		try {
			Object idAttr = request.getAttribute("id");
			if (idAttr instanceof String s && !s.isBlank())
				return UUID.fromString(s);

			String auth = request.getHeader("Authorization");
			if (auth == null || !auth.startsWith("Bearer "))
				return null;

			String token = auth.substring(7);
			if (tokenBlacklistService != null && tokenBlacklistService.isTokenBlacklisted(token))
				return null;

			String id = jwtUtil.getId(token);
			return (id != null && !id.isBlank()) ? UUID.fromString(id) : null;
		} catch (Exception e) {
			return null;
		}
	}

	/** 取得活動清單（允許未登入） */
	@GetMapping("/list")
	public ResponseEntity<List<EventResponse>> getEventList(
			@RequestParam(required = false) String keyword) {

		// 讓 Service 幫你把「正式/候補人數、候補設定、日期字串、主辦方」都組好
		List<EventResponse> list = eventService.listForAdmin(keyword);
		return ResponseEntity.ok(list);
	}

	/** 取得單一活動詳情（允許未登入） */
	@GetMapping("/{id}")
	public ResponseEntity<EventDetailDTO> getEventDetail(
			@PathVariable Integer id,
			HttpServletRequest request) {

		UUID currentUserId = getCurrentUserId(request);
		// 直接用 service 聚合，已帶 joined / participantCount / waitingCount / 候補設定 / 圖片
		EventDetailDTO dto = eventService.getEventDetail(id, currentUserId);
		return ResponseEntity.ok(dto);
	}

	/** 報名活動 */
	@PostMapping("/join")
	public ResponseEntity<Map<String, Object>> joinEvent(
			@RequestBody JoinRequest joinRequest,
			HttpServletRequest request) {

		UUID userId = getCurrentUserId(request);
		if (userId == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(Map.of("message", "請先登入才能報名活動"));
		}
		try {
			eventParticipantService.joinEvent(joinRequest.getEventId(), userId);
			return ResponseEntity.ok(Map.of("message", "報名成功"));
		} catch (RuntimeException e) {
			// 若你之後改成拋自訂 BlockedRejoinException，也可在這裡分流 403
			return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
		}
	}

	/** 取消報名 */
	@PostMapping("/cancel/{eventId}")
	public ResponseEntity<Map<String, String>> cancelEvent(
			@PathVariable Integer eventId,
			HttpServletRequest request) {

		UUID userId = getCurrentUserId(request);
		if (userId == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(Map.of("message", "請先登入才能取消報名"));
		}
		try {
			eventParticipantService.cancelEvent(eventId, userId);
			return ResponseEntity.ok(Map.of("message", "已成功取消報名"));
		} catch (RuntimeException e) {
			return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
		}
	}

	/** 目前登入者基本資料（前端 Join 表單預填） */
	@GetMapping("/user-info")
	public ResponseEntity<Map<String, Object>> getCurrentUserInfo(HttpServletRequest request) {
		UUID userId = getCurrentUserId(request);
		if (userId == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
					.body(Map.of("message", "請先登入才能取得個人資料"));
		}

		var userOpt = usersService.findUserById(userId);
		if (userOpt.isEmpty() || userOpt.get().getUsersDetail() == null) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("message", "找不到使用者資料"));
		}

		UsersDetail detail = userOpt.get().getUsersDetail();
		Map<String, Object> result = new HashMap<>();
		result.put("id", userId.toString());
		result.put("name", detail.getFullname());
		result.put("email", detail.getEmail());
		result.put("phone", detail.getPhone());
		result.put("address", detail.getAddress());
		return ResponseEntity.ok(result);
	}
}
