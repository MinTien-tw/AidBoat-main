package com.example.AidLink.controller.user;

import com.example.AidLink.dto.volunteer.VolunteerDTO;
import com.example.AidLink.dto.volunteer.VolunteerDetailDTO;
import com.example.AidLink.dto.volunteer.JoinVolunteerRequest;
import com.example.AidLink.service.VolunteerService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/user/volunteer")
public class UserVolunteerController {

    private final VolunteerService volunteerService;

    @Autowired
    public UserVolunteerController(VolunteerService volunteerService) {
        this.volunteerService = volunteerService;
    }

    // 取得所有志工招募活動（清單可不需要登入）
    @GetMapping("/list")
    public ResponseEntity<List<VolunteerDTO>> listAllRecruitments() {
        List<VolunteerDTO> list = volunteerService.getAllRecruitments();
        return ResponseEntity.ok(list);
    }

    // 取得單一志工招募活動 + 主辦方資訊（若未登入，joined 預設 false）
    @GetMapping("/{id}")
    public ResponseEntity<?> getVolunteerById(@PathVariable Long id, HttpServletRequest request) {
        try {
            String userIdStr = (String) request.getAttribute("id"); // 可能為 null（未登入）
            UUID userId = (userIdStr != null) ? UUID.fromString(userIdStr) : null;

            VolunteerDetailDTO dto = volunteerService.getVolunteerDetailById(id, userId);
            return ResponseEntity.ok(dto);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("參數錯誤");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("找不到該志工招募活動");
        }
    }

    // ✅ 報名志工招募：統一路徑參數、body 僅接 note
    @PostMapping("/join/{id}")
    public ResponseEntity<?> joinRecruitment(@PathVariable Long id,
            @RequestBody(required = false) JoinVolunteerRequest requestBody,
            HttpServletRequest request) {
        try {
            String userIdStr = (String) request.getAttribute("id");
            if (userIdStr == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("請先登入");
            }
            UUID userId = UUID.fromString(userIdStr);

            String note = (requestBody != null) ? requestBody.getNote() : null;

            boolean success = volunteerService.joinRecruitment(id, userId, note);
            if (!success) {
                // 已報名過，直接回目前狀態給前端
                VolunteerDetailDTO dto = volunteerService.getVolunteerDetailById(id, userId);
                return ResponseEntity.ok(dto);
            }

            // ✅ 直接回最新詳情（含 joined/participantCount）
            VolunteerDetailDTO dto = volunteerService.getVolunteerDetailById(id, userId);
            return ResponseEntity.ok(dto);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("參數錯誤");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ✅ 取消報名：結束後也回最新詳情 DTO
    @PostMapping("/cancel/{id}")
    public ResponseEntity<?> cancelRecruitment(@PathVariable Long id, HttpServletRequest request) {
        try {
            String userIdStr = (String) request.getAttribute("id");
            if (userIdStr == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("請先登入");
            }

            UUID userId = UUID.fromString(userIdStr);

            boolean success = volunteerService.cancelRecruitment(id, userId);
            VolunteerDetailDTO dto = volunteerService.getVolunteerDetailById(id, userId);

            return ResponseEntity.ok(dto);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("取消失敗：" + e.getMessage());
        }
    }

}
