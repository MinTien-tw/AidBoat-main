package com.example.AidLink.service;

import java.util.Date;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.AidLink.repository.DemandsRepository;
import com.example.AidLink.repository.DisasterInfoRepository;
import com.example.AidLink.repository.ItemsRepository;

@Service
public class StatsService {

    @Autowired
    private DemandsRepository demandsRepository;

    @Autowired
    private ItemsRepository itemsRepository;

    @Autowired
    private DisasterInfoRepository disasterInfoRepository;

    /**
     * 取得基本統計數據
     */
    public Map<String, Object> getBasicStats() {
        Map<String, Object> stats = new HashMap<>();

        try {
            // 需求統計
            Map<String, Object> demandsStats = new HashMap<>();
            demandsStats.put("total", demandsRepository.count());
            demandsStats.put("active", demandsRepository.countByStatusTrue());
            demandsStats.put("completed", demandsRepository.countByDoneTrue());
            demandsStats.put("recent", demandsRepository.countByCreatedAtAfter(new Date(System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000L)));
            stats.put("demands", demandsStats);

            // 物資品項統計
            Map<String, Object> itemsStats = new HashMap<>();
            itemsStats.put("total", itemsRepository.count());
            itemsStats.put("active", itemsRepository.countByStatusTrue());
            stats.put("items", itemsStats);

            // 災害統計
            Map<String, Object> disasterStats = new HashMap<>();
            disasterStats.put("total", disasterInfoRepository.count());
            disasterStats.put("recent", disasterInfoRepository.countByCreatedAtAfter(LocalDateTime.now().minusDays(30)));
            stats.put("disasters", disasterStats);

        } catch (Exception e) {
            // 發生錯誤時返回預設值
            Map<String, Object> demandsStats = new HashMap<>();
            demandsStats.put("total", 0);
            demandsStats.put("active", 0);
            demandsStats.put("completed", 0);
            demandsStats.put("recent", 0);
            stats.put("demands", demandsStats);

            Map<String, Object> itemsStats = new HashMap<>();
            itemsStats.put("total", 0);
            itemsStats.put("active", 0);
            stats.put("items", itemsStats);

            Map<String, Object> disasterStats = new HashMap<>();
            disasterStats.put("total", 0);
            disasterStats.put("recent", 0);
            stats.put("disasters", disasterStats);
        }

        return stats;
    }
}
