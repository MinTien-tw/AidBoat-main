package com.example.AidLink.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.AidLink.entity.Event;

@Repository
public interface EventRepository extends JpaRepository<Event, Integer> {

	// 依狀態查詢活動
	List<Event> findByEventStatus(Integer status);

	// 分頁搜尋活動
	Page<Event> findByEventTitleContainingIgnoreCase(String keyword, Pageable pageable);

	// 不分頁搜尋活動
	List<Event> findByEventTitleContainingIgnoreCase(String keyword);

	// 查單一活動（含主辦者與詳細）
	@Query("""
			    SELECT e FROM Event e
			    LEFT JOIN FETCH e.users u
			    LEFT JOIN FETCH u.usersDetail d
			    WHERE e.eventId = :id
			""")
	Optional<Event> findByIdWithUser(@Param("id") Integer id);
}
