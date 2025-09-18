//package com.example.AidLink.controller.frontend;
//
//import jakarta.servlet.http.HttpSession;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.domain.*;
//import org.springframework.http.*;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.servlet.mvc.support.RedirectAttributes;
//
//import com.example.AidLink.entity.Event;
//import com.example.AidLink.entity.EventParticipant;
//import com.example.AidLink.entity.Users;
//import com.example.AidLink.repository.EventParticipantRepository;
//import com.example.AidLink.repository.EventRepository;
//import com.example.AidLink.service.EventParticipantService;
//import com.example.AidLink.service.UsersService;
//
//import java.util.List;
//import java.util.Optional;
//import java.util.UUID;
//
///**
// * 前台活動控制器
// * 處理前台用戶的活動瀏覽、報名等功能
// */
//@Controller
//@RequestMapping("/event")
//public class FrontendEventController {
//
//	@Autowired
//	private EventRepository eventRepo;
//
//	@Autowired
//	private EventParticipantRepository eventParticipantRepository;
//
//	@Autowired
//	private UsersService usersService;
//	
//	@Autowired
//	private EventParticipantService eventParticipantService;
//
//	/**
//	 * 輔助方法：取得當前登入的使用者
//	 */
//	private Users getCurrentUser(HttpSession session) {
//		Object userIdObj = session.getAttribute("loginUserId");
//		if (userIdObj == null)
//			return null;
//
//		try {
//			UUID userId = userIdObj instanceof UUID ? (UUID) userIdObj : UUID.fromString(userIdObj.toString());
//			return usersService.findUserById(userId).orElse(null);
//		} catch (IllegalArgumentException e) {
//			return null;
//		}
//	}
//
//	/**
//	 * 顯示活動清單（報名人數 + 主辦方姓名）
//	 */
//	@GetMapping("/list")
//	public String showEventList(Model model, HttpSession session, @RequestParam(defaultValue = "1") int page,
//			@RequestParam(required = false) String keyword) {
//		String role = (String) session.getAttribute("loginUserRole");
//		int pageSize = 6;
//		Pageable pageable = PageRequest.of(page - 1, pageSize, Sort.by("eventDate").descending());
//
//		Page<Event> eventPage;
//
//		if (keyword != null && !keyword.trim().isEmpty()) {
//			// 使用自訂的搜尋方式
//			eventPage = eventRepo.findByEventTitleContainingIgnoreCase(keyword, pageable);
//		} else {
//			eventPage = eventRepo.findAll(pageable);
//		}
//
//		List<Event> events = eventPage.getContent();
//		for (Event event : events) {
//			// 報名人數
//			int count = eventParticipantRepository.countByEventId(event.getEventId());
//			event.setParticipantCount(count);
//
//			// 主辦方姓名
//			Users user = event.getUsers();
//			if (user != null && user.getUsersDetail() != null) {
//				event.setUserFullName(user.getUsersDetail().getUser_fullname());
//			} else {
//				event.setUserFullName("未知主辦方");
//			}
//		}
//
//		model.addAttribute("events", events);
//		model.addAttribute("currentPage", page);
//		model.addAttribute("totalPages", eventPage.getTotalPages());
//		model.addAttribute("user_role", role);
//		model.addAttribute("keyword", keyword);
//		
//		return "event/list";
//	}
//
//	/**
//	 * 活動圖片顯示
//	 */
//	@GetMapping("/image/{eventId}")
//	public ResponseEntity<byte[]> getEventImage(@PathVariable Integer eventId) {
//		Optional<Event> eventOpt = eventRepo.findById(eventId);
//		if (eventOpt.isPresent() && eventOpt.get().getEventImage() != null) {
//			Event event = eventOpt.get();
//			return ResponseEntity.ok()
//					.contentType(MediaType.IMAGE_JPEG)
//					.body(event.getEventImage());
//		}
//		return ResponseEntity.notFound().build();
//	}
//
//	/**
//	 * 報名活動
//	 */
//	@PostMapping("/join")
//	public String joinEvent(@RequestParam("eventId") Integer eventId, HttpSession session,
//			RedirectAttributes redirectAttributes) {
//		Users currentUser = getCurrentUser(session);
//		if (currentUser == null) {
//			redirectAttributes.addFlashAttribute("errorMsg", "請先登入");
//			return "redirect:/user/login";
//		}
//
//		try {
//			EventParticipant participant = eventParticipantService.joinEvent(eventId, currentUser.getId());
//			redirectAttributes.addFlashAttribute("successMsg", "報名成功！");
//		} catch (Exception e) {
//			redirectAttributes.addFlashAttribute("errorMsg", "報名失敗：" + e.getMessage());
//		}
//
//		return "redirect:/event/list";
//	}
//
//	/**
//	 * 活動詳細資料
//	 */
//	@GetMapping("/detail/{id}")
//	public String showEventDetail(@PathVariable("id") Integer id, Model model) {
//		Optional<Event> eventOpt = eventRepo.findById(id);
//		if (eventOpt.isPresent()) {
//			Event event = eventOpt.get();
//			
//			// 報名人數
//			int count = eventParticipantRepository.countByEventId(event.getEventId());
//			event.setParticipantCount(count);
//
//			// 主辦方姓名
//			Users user = event.getUsers();
//			if (user != null && user.getUsersDetail() != null) {
//				event.setUserFullName(user.getUsersDetail().getUser_fullname());
//			} else {
//				event.setUserFullName("未知主辦方");
//			}
//			
//			model.addAttribute("event", event);
//			return "event/detail";
//		}
//		return "redirect:/event/list";
//	}
//} 