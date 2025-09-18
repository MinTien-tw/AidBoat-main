package com.example.AidLink.controller.admin;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.AidLink.entity.VolunteerRecruitments;
import com.example.AidLink.repository.VolunteerRecruitmentsRepository;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/admin/volunteer-recruitments")
public class AdminVolunteerRecruitmentsController {

    @Autowired
    private VolunteerRecruitmentsRepository volunteerRecruitmentsRepository;

    // 取得所有招募活動
    @GetMapping
    public List<VolunteerRecruitments> getAll() {
        return volunteerRecruitmentsRepository.findAll();
    }

    // 取得單一招募活動
    @GetMapping("/{id}")
    public ResponseEntity<VolunteerRecruitments> getById(@PathVariable Long id) {
        Optional<VolunteerRecruitments> recruitment = volunteerRecruitmentsRepository.findById(id);
        return recruitment.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 新增招募活動
    @PostMapping("/add")
    public ResponseEntity<?> create(@RequestBody VolunteerRecruitments recruitments, HttpServletRequest request) {
        // 基本檢查
        UUID userId = UUID.fromString((String) request.getAttribute("id"));
        recruitments.setCreatedBy(userId.toString());

        if (recruitments.getTitle() == null || recruitments.getTitle().isBlank()) {
            return ResponseEntity.badRequest().body("標題不能為空");
        }
        if (recruitments.getRecruitNumber() <= 0) {
            return ResponseEntity.badRequest().body("招募人數必須大於 0");
        }
        if (recruitments.getStartTime() == null || recruitments.getEndTime() == null) {
            return ResponseEntity.badRequest().body("開始與結束時間必填");
        }
        if (recruitments.getCreatedBy() == null || recruitments.getCreatedBy().isBlank()) {
            return ResponseEntity.badRequest().body("缺少 createdBy (創建者)");
        }

        VolunteerRecruitments saved = volunteerRecruitmentsRepository.save(recruitments);
        return ResponseEntity.ok(saved);
    }

    // 修改招募活動
    @PutMapping("/update/{id}")
    public ResponseEntity<VolunteerRecruitments> update(@PathVariable Long id,
            @RequestBody VolunteerRecruitments recruitmentDetails) {
        return volunteerRecruitmentsRepository.findById(id)
                .map(existing -> {
                    existing.setTitle(recruitmentDetails.getTitle());
                    existing.setDescription(recruitmentDetails.getDescription());
                    existing.setLocation(recruitmentDetails.getLocation());
                    existing.setRecruitNumber(recruitmentDetails.getRecruitNumber());
                    existing.setStartTime(recruitmentDetails.getStartTime());
                    existing.setEndTime(recruitmentDetails.getEndTime());
                    existing.setCreatedBy(recruitmentDetails.getCreatedBy());
                    VolunteerRecruitments updated = volunteerRecruitmentsRepository.save(existing);
                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // 刪除招募活動
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Optional<VolunteerRecruitments> existingOpt = volunteerRecruitmentsRepository.findById(id);
        if (existingOpt.isPresent()) {
            volunteerRecruitmentsRepository.delete(existingOpt.get());
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
