package com.example.AidLink.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.AidLink.entity.ItemCategories;
import com.example.AidLink.repository.ItemCategoriesRepository;

@Service
public class ItemCategoriesService {

    @Autowired
    private ItemCategoriesRepository itemCategoriesRepo;

    // 直接回傳 Entity 列表
    public List<ItemCategories> findAllCategories() {
        return itemCategoriesRepo.findAll();
    }

    public ItemCategories findById(Integer id) {
        return itemCategoriesRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("找不到該分類"));
    }
}