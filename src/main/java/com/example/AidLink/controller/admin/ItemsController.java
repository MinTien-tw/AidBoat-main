package com.example.AidLink.controller.admin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.AidLink.dto.MessageDTO;
import com.example.AidLink.dto.items.ItemCreate;
import com.example.AidLink.dto.items.ItemResponse;
import com.example.AidLink.dto.items.ItemUpdate;
import com.example.AidLink.entity.ItemCategories;
import com.example.AidLink.service.ItemCategoriesService;
import com.example.AidLink.service.ItemsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/admin/items")
@Tag(name = "物資品項管理", description = "用於管理物資品項")
public class ItemsController {
    
    @Autowired
    private ItemsService itemsService;

    @Autowired
    private ItemCategoriesService itemCategoriesService;

    // 查詢所有物資品項
    @GetMapping("/list")
    @Operation(summary = "取得所有物資品項", description = "取得所有物資品項")
    @ApiResponse(responseCode = "200", description = "取得所有物資品項成功")
    public Map<String, Object> list(HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<ItemResponse> items = itemsService.findAllItems(request);
            response.put("items", items);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "處理失敗");
        }
        return response;
    }

    // 查詢單一物資品項
    @GetMapping("/{id}")
    @Operation(summary = "取得單一物資品項", description = "根據ID取得物資品項")
    @ApiResponse(responseCode = "200", description = "取得物資品項成功")
    public ItemResponse getItemById(@PathVariable Integer id) {
        return itemsService.findItemById(id);
    }

    // 新增物資品項
    @PostMapping("/add")
    @Operation(summary = "新增物資品項", description = "新增物資品項")
    @ApiResponse(responseCode = "200", description = "新增物資品項成功")
    public ItemResponse addItem(@RequestBody ItemCreate itemCreate, HttpServletRequest request) {
        try {
            ItemResponse itemResponse = itemsService.addItems(itemCreate, request);
            return itemResponse;
        } catch (Exception e) {
            // 記錄詳細錯誤資訊
            System.err.println("新增物資品項失敗: " + e.getMessage());
            e.printStackTrace();
            // 拋出包含原始錯誤資訊的異常
            throw new RuntimeException("新增物資品項失敗: " + e.getMessage(), e);
        }
    }

    // 編輯物資品項
    @PutMapping("/edit/{id}")
    @Operation(summary = "編輯物資品項", description = "編輯物資品項")
    @ApiResponse(responseCode = "200", description = "編輯物資品項成功")
    @ApiResponse(responseCode = "404", description = "找不到該物資品項")
    public ItemResponse editItem(@PathVariable Integer id, @RequestBody ItemUpdate itemUpdate) {
        try {
            ItemResponse itemResponse = itemsService.updateByItem(id, itemUpdate);
            return itemResponse;
        } catch (Exception e) {
            throw new RuntimeException("編輯物資品項失敗");
        }
    }

    // 刪除物資品項
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "刪除物資品項", description = "刪除物資品項")
    @ApiResponse(responseCode = "200", description = "刪除物資品項成功")
    public MessageDTO remove(@PathVariable Integer id) {
        MessageDTO response = new MessageDTO();
        try {
            itemsService.deleteItems(id);
            response.setSuccess(true);
            response.setMessage("刪除成功");
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage(e.getMessage());
        }
        return response;
    }

    @GetMapping("/category")
    @Operation(summary = "取得所有類別", description = "取得所有類別")
    @ApiResponse(responseCode = "200", description = "取得所有類別成功")
    public List<ItemCategories> getCategories() {
        return itemCategoriesService.findAllCategories();
    }
}
