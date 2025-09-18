package com.example.AidLink.entity;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "event_participants", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "event_id", "user_id", "status" }) })
public class EventParticipant {

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id", referencedColumnName = "id", insertable = false, updatable = false)
	private Users users;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(name = "event_id", nullable = false)
	private Integer eventId;

	@Column(name = "user_id", nullable = false)
	private UUID userId;

	/** 報名時間 */
	@Column(name = "participate_time", nullable = false)
	private LocalDateTime participateTime;

	/** 狀態：JOINED / CANCELED */
	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 20)
	private ParticipantStatus status;

	/** 取消時間（僅在 CANCELED 狀態下有值） */
	@Column(name = "canceled_at")
	private LocalDateTime canceledAt;

	@Column(name = "is_waiting", nullable = false)
	private boolean waiting = false;

	@PrePersist
	public void prePersist() {
		if (participateTime == null) {
			participateTime = LocalDateTime.now();
		}
		if (status == null) {
			status = ParticipantStatus.JOINED;
		}
	}
}
