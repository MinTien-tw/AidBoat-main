package com.example.AidLink.repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.AidLink.entity.Demands;
import com.example.AidLink.entity.Users;

@Repository
public interface DemandsRepository extends JpaRepository<Demands, Integer> {
    
    // 根據用戶查詢所有需求
    List<Demands> findByUser(Users user);
    
    // 根據用戶查詢未刪除的需求
    List<Demands> findByUserAndIsDeletedFalse(Users user);
    
    // 根據用戶和狀態查詢需求
    List<Demands> findByUserAndStatusAndIsDeletedFalse(Users user, Boolean status);
    
    // 使用 JPQL 查詢用戶的需求（包含用戶資訊）
    @Query("SELECT d FROM Demands d JOIN FETCH d.user WHERE d.user = :user AND d.isDeleted = false")
    List<Demands> findDemandsByUserWithUserInfo(@Param("user") Users user);
    
    // 查詢所有需求，包含用戶和用戶詳細資訊
    @Query("SELECT DISTINCT d FROM Demands d LEFT JOIN FETCH d.user u LEFT JOIN FETCH u.usersDetail WHERE d.isDeleted = false")
    List<Demands> findAllWithUserDetails();

    // 根據 ID 查詢需求，預先載入 demandItems 和 item 關聯資料
    @Query("SELECT DISTINCT d FROM Demands d LEFT JOIN FETCH d.demandItems di LEFT JOIN FETCH di.item WHERE d.id = :id")
    Optional<Demands> findByIdWithDemandItems(@Param("id") Integer id);
    
    // 根據 ID 查詢需求，包含用戶詳細資訊
    @Query("SELECT DISTINCT d FROM Demands d LEFT JOIN FETCH d.user u LEFT JOIN FETCH u.usersDetail WHERE d.id = :id")
    Optional<Demands> findByIdWithUserDetails(@Param("id") Integer id);

    // SELECT * FROM demands WHERE is_deleted = false
    List<Demands> findAllByIsDeletedFalse();
    
    @Query("SELECT d FROM Demands d WHERE d.done = true AND d.isDeleted = false")
    List<Demands> findByDone(boolean done);
    
    // 統計活躍需求數量
    @Query("SELECT COUNT(d) FROM Demands d WHERE d.status = true AND d.isDeleted = false")
    Long countByStatusTrue();
    
    // 統計已完成需求數量
    @Query("SELECT COUNT(d) FROM Demands d WHERE d.done = true AND d.isDeleted = false")
    Long countByDoneTrue();
    
    // 統計最近創建的需求數量
    @Query("SELECT COUNT(d) FROM Demands d WHERE d.createdAt > :date AND d.isDeleted = false")
    Long countByCreatedAtAfter(@Param("date") Date date);
    
}
