// src/main/java/com/example/AidLink/controller/admin/AdminEventController.java
package com.example.AidLink.controller.admin;

import com.example.AidLink.dto.event.EventParticipantDTO;
import com.example.AidLink.dto.event.EventResponse;
import com.example.AidLink.entity.Event;
import com.example.AidLink.entity.Users;
import com.example.AidLink.service.EventService;
import com.example.AidLink.service.UsersService;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping("/admin/event")
public class AdminEventController {

	@Autowired
	private EventService eventService;
	@Autowired
	private UsersService usersService;
	@Autowired
	private ObjectMapper objectMapper;

	/* -------------------- 新增活動 -------------------- */
	@PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> addEvent(
			@RequestPart("eventData") String eventData,
			@RequestPart(value = "eventImage", required = false) MultipartFile eventImage,
			HttpServletRequest request) {

		try {
			// 1) 取得登入者
			String userIdStr = (String) request.getAttribute("id");
			if (userIdStr == null) {
				return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
						.body(Map.of("error", "請先登入"));
			}
			UUID userId = UUID.fromString(userIdStr);

			// 2) 解析活動
			Event event = objectMapper.readValue(eventData, Event.class);
			event.setEventId(null); // 保險：新增一定是 null

			// 3) 主辦者關聯
			Users currentUser = usersService.findUserById(userId).orElse(null);
			if (currentUser == null) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body(Map.of("error", "找不到目前登入者"));
			}
			event.setUsers(currentUser);

			// 4) 送圖
			if (eventImage != null && !eventImage.isEmpty()) {
				event.setEventImage(eventImage.getBytes());
				event.setEventImageType(eventImage.getContentType()); // 存 image/png 或 image/jpeg
			}
			// 5) 合法性檢核（含候補）
			List<String> errs = validateEvent(event);
			if (!errs.isEmpty()) {
				return ResponseEntity.badRequest().body(Map.of("errors", errs));
			}

			Event saved = eventService.createEvent(event);
			return ResponseEntity.ok(Map.of("message", "活動新增成功!", "eventId", saved.getEventId()));
		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("error", "JSON 解析或圖片處理失敗", "details", e.getMessage()));
		}
	}

	/* -------------------- 更新活動 -------------------- */
	@PutMapping(value = "/update/{eventId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> updateEvent(
			@PathVariable Integer eventId,
			@RequestPart("eventData") String eventData,
			@RequestPart(value = "eventImage", required = false) MultipartFile eventImage) {

		try {
			Event updatedData = objectMapper.readValue(eventData, Event.class);

			Event original = eventService.getById(eventId)
					.orElseThrow(() -> new RuntimeException("活動不存在"));

			// 覆蓋可編輯欄位
			original.setEventTitle(updatedData.getEventTitle());
			original.setEventDescription(updatedData.getEventDescription());
			original.setEventLocation(updatedData.getEventLocation());
			original.setEventStartDate(updatedData.getEventStartDate());
			original.setEventEndDate(updatedData.getEventEndDate());
			original.setEventCapacity(updatedData.getEventCapacity());
			original.setEventStatus(updatedData.getEventStatus());
			original.setEventRegistrationStartAt(updatedData.getEventRegistrationStartAt());
			original.setEventRegistrationEndAt(updatedData.getEventRegistrationEndAt());
			// 候補設定
			original.setAllowWaitlist(updatedData.getAllowWaitlist());
			original.setWaitlistCapacity(updatedData.getWaitlistCapacity());

			List<String> errs = validateEvent(original);
			if (!errs.isEmpty()) {
				return ResponseEntity.badRequest().body(Map.of("errors", errs));
			}

			eventService.updateEvent(original, eventImage);
			return ResponseEntity.ok(Map.of("message", "活動更新成功!"));
		} catch (IOException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(Map.of("error", "JSON 解析或圖片處理失敗", "details", e.getMessage()));
		} catch (RuntimeException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("error", e.getMessage()));
		}
	}

	/* -------------------- 刪除活動 -------------------- */
	@DeleteMapping("/delete/{eventId}")
	public ResponseEntity<?> deleteEvent(@PathVariable Integer eventId) {
		eventService.deleteEvent(eventId);
		return ResponseEntity.ok(Map.of("message", "活動刪除成功!"));
	}

	/* -------------------- 取得所有活動（管理端列表）-------------------- */
	@GetMapping("/list")
	public ResponseEntity<?> getAllEvents(@RequestParam(required = false) String keyword) {
		// 直接使用 service 聚合好的 DTO（含: 正式/候補人數、候補設定、日期字串）
		List<EventResponse> list = eventService.listForAdmin(keyword);
		return ResponseEntity.ok(list);
	}

	/* -------------------- 取得單一活動（後台編輯用） -------------------- */
	@GetMapping("/get/{eventId}")
	public ResponseEntity<Event> getEvent(@PathVariable Integer eventId) {
		return eventService.getById(eventId)
				.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

	/* -------------------- 取得活動圖片 -------------------- */
	@GetMapping("/event_image/{eventId}")
	public ResponseEntity<byte[]> getEventImage(@PathVariable Integer eventId) {
		Optional<Event> eventOpt = eventService.getById(eventId);
		if (eventOpt.isEmpty())
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();

		Event event = eventOpt.get();
		byte[] image = event.getEventImage();
		if (image == null || image.length == 0)
			return ResponseEntity.status(HttpStatus.NOT_FOUND).build();

		HttpHeaders headers = new HttpHeaders();
		String type = (event.getEventImageType() != null) ? event.getEventImageType() : "image/jpeg";
		headers.setContentType(MediaType.parseMediaType(type));
		headers.setContentLength(image.length);
		return new ResponseEntity<>(image, headers, HttpStatus.OK);
	}

	/* -------------------- 報名名單（管理端 Modal） -------------------- */
	@GetMapping("/participants/{eventId}")
	public ResponseEntity<?> getParticipantsByEvent(@PathVariable Integer eventId) {
		return ResponseEntity.ok(eventService.getEventParticipants(eventId));
	}

	/* -------------------- 報名人數（正式/候補可分開：這裡示範回正式） -------------------- */
	@GetMapping("/{eventId}/participants/count")
	public ResponseEntity<?> countParticipantsByEvent(@PathVariable Integer eventId) {
		// 若要更細緻可在 service 包一個方法；這裡直接回前台已用的 participantCount
		var detail = eventService.getEventDetail(eventId, null);
		return ResponseEntity.ok(Map.of(
				"eventId", eventId,
				"joined", detail.getParticipantCount(),
				"waiting", detail.getWaitingCount()));
	}

	/* -------------------- 匯出 CSV -------------------- */
	@GetMapping("/{eventId}/export")
	public void exportEventParticipantsCSV(@PathVariable Integer eventId, HttpServletResponse response) {
		try {
			response.setContentType("text/csv; charset=UTF-8");
			response.setHeader("Content-Disposition", "attachment; filename=event_" + eventId + "_participants.csv");
			// BOM for Excel
			response.getOutputStream().write(new byte[] { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF });

			List<EventParticipantDTO> participants = eventService.getEventParticipants(eventId);

			try (OutputStreamWriter osw = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8);
					PrintWriter writer = new PrintWriter(osw)) {

				writer.println("姓名,電話,Email,報名時間,地址"); // 需要狀態/候補可再加兩欄

				for (EventParticipantDTO p : participants) {
					writer.printf("%s,%s,%s,%s,%s%n",
							safe(p.getFullname()), // ← 修正：使用 name
							safe(p.getPhone()),
							safe(p.getEmail()),
							safe(String.valueOf(p.getJoinTime())),
							safe(p.getAddress()));
				}
				writer.flush();
			}
		} catch (IOException e) {
			throw new RuntimeException("匯出報名名單失敗", e);
		}
	}

	/* -------------------- 共用：輸出 CSV 轉義 -------------------- */
	private String safe(String input) {
		if (input == null)
			return "";
		return "\"" + input.replace("\"", "\"\"") + "\"";
	}

	/* -------------------- 共用：後端基本檢核（含候補） -------------------- */
	private List<String> validateEvent(Event e) {
		List<String> errs = new ArrayList<>();
		if (e.getEventStartDate() != null && e.getEventEndDate() != null &&
				!e.getEventStartDate().isBefore(e.getEventEndDate())) {
			errs.add("活動開始時間需早於活動結束時間");
		}
		if (e.getEventRegistrationStartAt() != null && e.getEventRegistrationEndAt() != null &&
				!e.getEventRegistrationStartAt().isBefore(e.getEventRegistrationEndAt())) {
			errs.add("報名開始時間需早於報名截止時間");
		}
		if (e.getEventRegistrationEndAt() != null && e.getEventStartDate() != null &&
				!e.getEventRegistrationEndAt().isBefore(e.getEventStartDate())) {
			errs.add("報名截止時間需早於活動開始時間");
		}
		if (e.getEventCapacity() != null && e.getEventCapacity() < 0) {
			errs.add("活動人數上限不可為負數");
		}
		// 候補檢核
		if (Boolean.TRUE.equals(e.getAllowWaitlist())) {
			if (e.getWaitlistCapacity() != null && e.getWaitlistCapacity() < 0) {
				errs.add("候補人數上限不可為負數");
			}
		} else {
			// 未開放候補 → 自動忽略候補上限（可視需求改為報錯）
			e.setWaitlistCapacity(null);
		}
		return errs;
	}
}
