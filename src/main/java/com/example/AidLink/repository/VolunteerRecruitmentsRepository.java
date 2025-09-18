package com.example.AidLink.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.AidLink.entity.VolunteerRecruitments;

public interface VolunteerRecruitmentsRepository extends JpaRepository<VolunteerRecruitments, Long> {

    List<VolunteerRecruitments> findByCreatedBy(String createdBy);
}
