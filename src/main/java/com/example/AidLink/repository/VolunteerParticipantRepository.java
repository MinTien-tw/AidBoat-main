package com.example.AidLink.repository;

import com.example.AidLink.entity.VolunteerParticipant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VolunteerParticipantRepository extends JpaRepository<VolunteerParticipant, Long> {

    int countByVolunteerId(Long volunteerId);

    List<VolunteerParticipant> findByUserId(UUID userId);

    boolean existsByUserIdAndVolunteerId(UUID userId, Long volunteerId);

    Optional<VolunteerParticipant> findByUserIdAndVolunteerId(UUID userId, Long volunteerId);
}
