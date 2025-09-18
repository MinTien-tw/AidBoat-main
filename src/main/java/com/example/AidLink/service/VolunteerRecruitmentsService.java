package com.example.AidLink.service;

import com.example.AidLink.entity.VolunteerRecruitments;

import java.util.List;
import java.util.Optional;

public interface VolunteerRecruitmentsService {

    // 取得所有招募活動
    List<VolunteerRecruitments> getAll();

    // 取得單一招募活動
    Optional<VolunteerRecruitments> getById(Long id);

    // 新增招募活動
    VolunteerRecruitments create(VolunteerRecruitments recruitment);

    // 更新招募活動
    VolunteerRecruitments update(Long id, VolunteerRecruitments recruitmentDetails);

    // 刪除招募活動
    void delete(Long id);
}
