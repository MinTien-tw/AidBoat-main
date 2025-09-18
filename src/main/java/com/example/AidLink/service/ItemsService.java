package com.example.AidLink.service;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.Map;
import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.AidLink.dto.items.ItemCreate;
import com.example.AidLink.dto.items.ItemResponse;
import com.example.AidLink.dto.items.ItemUpdate;
import com.example.AidLink.entity.Items;
import com.example.AidLink.entity.Users;
import com.example.AidLink.repository.ItemCategoriesRepository;
import com.example.AidLink.repository.ItemsRepository;
import com.example.AidLink.repository.UsersRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;

@Service
public class ItemsService {

    @Autowired
    private ItemsRepository itemsRepo;

    @Autowired
    private ItemCategoriesRepository itemCategoriesRepo;

    @Autowired
    private UsersRepository usersRepository;

    // 私有方法：取得當前登入用戶
    private Users getCurrentUser(HttpServletRequest request) {
        String userId = (String) request.getAttribute("id");
        if (userId == null) {
            throw new RuntimeException("無法取得用戶資訊，請重新登入");
        }

        try {
            UUID userUuid = UUID.fromString(userId);
            Optional<Users> user = usersRepository.findById(userUuid);
            if (user.isEmpty()) {
                throw new RuntimeException("找不到用戶資訊");
            }
            return user.get();
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("用戶ID格式不正確: " + userId);
        }
    }

    // 查詢當前用戶的所有物資品項
    public List<ItemResponse> findAllItems(HttpServletRequest request) {
        // 取得當前用戶
        Users user = getCurrentUser(request);

        // 使用新的 Repository 方法查詢用戶的物資品項
        List<Items> items = itemsRepo.findItemsByUserWithCategories(user);
        
        List<ItemResponse> itemResponses = new ArrayList<>();
        for (Items item : items) {
            itemResponses.add(convertToItemResponse(item));
        }
        return itemResponses;
    }

    // 根據分類查詢當前用戶的物資品項
    public List<ItemResponse> findItemsByCategory(HttpServletRequest request, Integer categoryId) {
        Users user = getCurrentUser(request);

        List<Items> items = itemsRepo.findByUserAndItemCategoriesIdAndIsDeletedFalse(user, categoryId);
        
        List<ItemResponse> itemResponses = new ArrayList<>();
        for (Items item : items) {
            itemResponses.add(convertToItemResponse(item));
        }
        return itemResponses;
    }

    // 根據狀態查詢當前用戶的物資品項
    public List<ItemResponse> findItemsByStatus(HttpServletRequest request, boolean status) {
        Users user = getCurrentUser(request);

        List<Items> items = itemsRepo.findByUserAndStatusAndIsDeletedFalse(user, status);
        
        List<ItemResponse> itemResponses = new ArrayList<>();
        for (Items item : items) {
            itemResponses.add(convertToItemResponse(item));
        }
        return itemResponses;
    }

    // 查詢當前用戶的物資品項統計資訊
    public Map<String, Object> getItemsStatistics(HttpServletRequest request) {
        Users user = getCurrentUser(request);

        List<Items> allItems = itemsRepo.findByUserAndIsDeletedFalse(user);
        List<Items> activeItems = itemsRepo.findByUserAndStatusAndIsDeletedFalse(user, true);
        List<Items> inactiveItems = itemsRepo.findByUserAndStatusAndIsDeletedFalse(user, false);

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalItems", allItems.size());
        statistics.put("activeItems", activeItems.size());
        statistics.put("inactiveItems", inactiveItems.size());
        
        return statistics;
    }

    // 轉換為 ItemResponse DTO
    private ItemResponse convertToItemResponse(Items item) {
        ItemResponse itemResponse = new ItemResponse();
        itemResponse.setId(item.getId());
        itemResponse.setName(item.getName());
        itemResponse.setDescription(item.getDescription());
        itemResponse.setUnit(item.getUnit());
        itemResponse.setStatus(item.isStatus());
        itemResponse.setCategory_id(item.getItemCategories().getId());
        itemResponse.setCategory_name(item.getItemCategories().getName());

        if (item.getImage() != null) {
            String base64Image = Base64.getEncoder().encodeToString(item.getImage());
            itemResponse.setImage(base64Image);
        }

        itemResponse.setCreatedAt(
                item.getCreatedAt() != null ? item.getCreatedAt().toString() : null);
        itemResponse.setUpdatedAt(
                item.getUpdatedAt() != null ? item.getUpdatedAt().toString() : null);

        return itemResponse;
    }

    // 查詢單一物資品項
    public ItemResponse findItemById(Integer id) {
        Items item = itemsRepo.findById(id).orElseThrow(() -> new RuntimeException("找不到該物資品項"));

        if (item.isDeleted()) {
            throw new RuntimeException("該物資品項已經被刪除");
        }
        return convertToItemResponse(item);
    }

    // 更新物資品項
    @Transactional
    public ItemResponse updateByItem(Integer id, ItemUpdate itemUpdate) {
        Items existingItem = itemsRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("找不到該物資品項"));

        existingItem.setName(itemUpdate.getName());
        existingItem.setDescription(itemUpdate.getDescription());
        existingItem.setUnit(itemUpdate.getUnit());
        existingItem.setStatus(itemUpdate.isStatus());

        // 處理圖片：只有當圖片不為 null 且不為空字串時才設定
        if (itemUpdate.getImage() != null && !itemUpdate.getImage().trim().isEmpty()) {
            try {
                // 檢查是否為有效的 base64 圖片格式
                if (itemUpdate.getImage().contains(",")) {
                    existingItem.setImage(Base64.getDecoder().decode(itemUpdate.getImage().split(",")[1]));
                } else {
                    existingItem.setImage(Base64.getDecoder().decode(itemUpdate.getImage()));
                }
            } catch (Exception e) {
                // 如果圖片格式不正確，設定為 null
                existingItem.setImage(null);
            }
        } else {
            existingItem.setImage(null);
        }

        if (itemUpdate.getCategory_id() != null) {
            existingItem.setItemCategories(itemCategoriesRepo.findById(itemUpdate.getCategory_id())
                    .orElseThrow(() -> new RuntimeException("找不到該分類")));
        }
        Items updatedItem = itemsRepo.save(existingItem);

        return convertToItemResponse(updatedItem);
    }

    // 新增物資品項
    @Transactional
    public ItemResponse addItems(ItemCreate itemCreate, HttpServletRequest request) {
        // 取得當前用戶
        Users user = getCurrentUser(request);
        
        // 驗證必填欄位
        if (itemCreate.getName() == null || itemCreate.getName().trim().isEmpty()) {
            throw new RuntimeException("物資名稱不能為空");
        }
        if (itemCreate.getCategory_id() == null) {
            throw new RuntimeException("物資類別不能為空");
        }
        if (itemCreate.getUnit() == null || itemCreate.getUnit().trim().isEmpty()) {
            throw new RuntimeException("物資單位不能為空");
        }
        
        Items item = new Items();
        item.setUser(user);
        item.setName(itemCreate.getName());
        item.setDescription(itemCreate.getDescription());
        item.setUnit(itemCreate.getUnit());
        item.setStatus(itemCreate.getStatus());

        // 處理圖片：只有當圖片不為 null 且不為空字串時才設定
        if (itemCreate.getImage() != null && !itemCreate.getImage().trim().isEmpty()) {
            try {
                // 檢查是否為有效的 base64 圖片格式
                if (itemCreate.getImage().contains(",")) {
                    item.setImage(Base64.getDecoder().decode(itemCreate.getImage().split(",")[1]));
                } else {
                    item.setImage(Base64.getDecoder().decode(itemCreate.getImage()));
                }
            } catch (Exception e) {
                // 如果圖片格式不正確，設定為 null
                item.setImage(null);
            }
        } else {
            item.setImage(null);
        }

        // 設定物資類別
        item.setItemCategories(itemCategoriesRepo.findById(itemCreate.getCategory_id())
                .orElseThrow(() -> new RuntimeException("找不到該分類，分類ID: " + itemCreate.getCategory_id())));
        
        Items newItem = itemsRepo.save(item);
        return convertToItemResponse(newItem);
    }

    // 刪除物資品項
    @Transactional
    public void deleteItems(Integer id) {
        // 當找不到 id 時，拋出 EntityNotFoundException
        Items item = itemsRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("找不到該物資品項"));

        if (item.isDeleted()) {
            throw new RuntimeException("該物資品項已經被刪除");
        }

        item.setIsDeleted(true);
        itemsRepo.save(item);
    }

    // 檢查物資品項是否存在
    @Transactional
    public boolean exists(Integer id) {
        return itemsRepo.existsById(id);
    }
}