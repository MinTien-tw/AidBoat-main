package com.example.AidLink.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.AidLink.dto.event.EventParticipantDTO;

import com.example.AidLink.entity.EventParticipant;
import com.example.AidLink.entity.ParticipantStatus; // << 新增：請建立 Enum

@Repository
public interface EventParticipantRepository1 extends JpaRepository<EventParticipant, Integer> {

        // 是否已 JOINED（不分正式/候補）
        Optional<EventParticipant> findByEventIdAndUserIdAndStatus(
                        Integer eventId, UUID userId, ParticipantStatus status);

        // 統計 JOINED（正式/候補 分開）
        int countByEventIdAndStatusAndWaiting(
                        Integer eventId, ParticipantStatus status, boolean waiting);

        // 最近一次取消（24h 限制用）
        EventParticipant findTop1ByEventIdAndUserIdAndStatusOrderByCanceledAtDesc(
                        Integer eventId, UUID userId, ParticipantStatus status);

        // Admin 名單 → 直接回傳 EventParticipantDTO
        @Query("""
                            select new com.example.AidLink.dto.event.EventParticipantDTO(
                                ep.id,
                                ud.fullname,
                                ud.email,
                                ud.phone,
                                ud.address,
                                ep.status,
                                ep.waiting,
                                ep.participateTime
                            )
                            from EventParticipant ep
                            join ep.users u
                            join u.usersDetail ud
                            where ep.eventId = :eventId
                            order by ep.participateTime desc
                        """)
        List<EventParticipantDTO> findParticipantDTOsByEventId(@Param("eventId") Integer eventId);

        EventParticipant findTopByEventIdAndStatusAndWaitingOrderByParticipateTimeAsc(
                        Integer eventId, ParticipantStatus status, boolean waiting);
}
