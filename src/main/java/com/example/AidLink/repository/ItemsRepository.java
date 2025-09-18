package com.example.AidLink.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.AidLink.entity.Items;
import com.example.AidLink.entity.Users;

public interface ItemsRepository extends JpaRepository<Items, Integer>{
    
    // 根據用戶查詢所有物資品項
    List<Items> findByUser(Users user);
    
    // 根據用戶查詢未刪除的物資品項
    List<Items> findByUserAndIsDeletedFalse(Users user);
    
    // 根據用戶和分類查詢未刪除的物資品項
    List<Items> findByUserAndItemCategoriesIdAndIsDeletedFalse(Users user, Integer categoryId);
    
    // 根據用戶和狀態查詢未刪除的物資品項
    List<Items> findByUserAndStatusAndIsDeletedFalse(Users user, boolean status);
    
    // 使用 JPQL 查詢用戶的物資品項（包含分類資訊）
    @Query("SELECT i FROM Items i JOIN FETCH i.itemCategories WHERE i.user = :user AND i.isDeleted = false")
    List<Items> findItemsByUserWithCategories(@Param("user") Users user);
    
    // 統計活躍物資品項數量
    @Query("SELECT COUNT(i) FROM Items i WHERE i.status = true AND i.isDeleted = false")
    Long countByStatusTrue();
    
}
