package com.example.AidLink.service;

import com.example.AidLink.dto.volunteer.VolunteerDTO;
import com.example.AidLink.dto.volunteer.VolunteerDetailDTO;
import com.example.AidLink.entity.UsersDetail;
import com.example.AidLink.entity.VolunteerParticipant;
import com.example.AidLink.entity.VolunteerRecruitments;
import com.example.AidLink.repository.UsersDetailsRepository;
import com.example.AidLink.repository.VolunteerParticipantRepository;
import com.example.AidLink.repository.VolunteerRecruitmentsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class VolunteerService {

    private final VolunteerRecruitmentsRepository repository;
    private final UsersDetailsRepository usersDetailsRepository;
    private final VolunteerParticipantRepository participantRepository;

    public VolunteerService(VolunteerRecruitmentsRepository repository,
            UsersDetailsRepository usersDetailsRepository,
            VolunteerParticipantRepository participantRepository) {
        this.repository = repository;
        this.usersDetailsRepository = usersDetailsRepository;
        this.participantRepository = participantRepository;
    }

    // 取得所有招募活動
    public List<VolunteerDTO> getAllRecruitments() {
        return repository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // 取得單一招募活動
    public VolunteerDTO getVolunteerById(Long id) {
        return repository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new RuntimeException("找不到該志工招募活動，id=" + id));
    }

    // 報名志工活動
    @Transactional
    public boolean joinRecruitment(Long volunteerId, UUID userId, String note) {
        // 檢查是否已報名
        if (participantRepository.existsByUserIdAndVolunteerId(userId, volunteerId)) {
            return false;
        }

        VolunteerParticipant participant = new VolunteerParticipant();
        participant.setVolunteerId(volunteerId);
        participant.setUserId(userId);
        participant.setNote(note);
        participant.setParticipateTime(LocalDateTime.now());

        participantRepository.save(participant);
        return true;
    }

    // 取消報名志工活動
    @Transactional
    public boolean cancelRecruitment(Long volunteerId, UUID userId) {
        List<VolunteerParticipant> participants = participantRepository
                .findByUserId(userId)
                .stream()
                .filter(p -> p.getVolunteerId().equals(volunteerId))
                .toList();

        if (participants.isEmpty()) {
            return false;
        }

        participantRepository.deleteAll(participants);
        return true;
    }

    // 取得單一招募活動 + 主辦方資訊 + 報名狀態
    public VolunteerDetailDTO getVolunteerDetailById(Long id, UUID userId) {
        VolunteerRecruitments volunteer = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("找不到該志工招募活動，id=" + id));

        UsersDetail organizer = null;
        try {
            UUID organizerId = UUID.fromString(volunteer.getCreatedBy());
            organizer = usersDetailsRepository.findById(organizerId).orElse(null);
        } catch (IllegalArgumentException e) {
            organizer = null;
        }

        // 報名狀態
        boolean joined = false;
        int participantCount = participantRepository.countByVolunteerId(id);
        if (userId != null) {
            joined = participantRepository.existsByUserIdAndVolunteerId(userId, id);
        }

        VolunteerDetailDTO dto = new VolunteerDetailDTO(volunteer, organizer);
        dto.setJoined(joined);
        dto.setParticipantCount(participantCount);

        return dto;
    }

    // Entity -> DTO
    private VolunteerDTO convertToDTO(VolunteerRecruitments entity) {
        VolunteerDTO dto = new VolunteerDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setLocation(entity.getLocation());
        dto.setRecruitNumber(entity.getRecruitNumber());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setCreatedBy(entity.getCreatedBy());
        return dto;
    }
}
