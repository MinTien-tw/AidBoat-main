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
import com.example.AidLink.dto.demands.DemandRequest;
import com.example.AidLink.dto.demands.DemandResponse;
import com.example.AidLink.dto.demands.DemandUpdate;
import com.example.AidLink.service.DemandService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/admin/demand")
@Tag(name = "需求管理", description = "用於管理需求")
public class DemandController {

    @Autowired
    private DemandService demandService;

    
    // 查詢當前用戶的所有需求
    @GetMapping("/list")
    @Operation(summary = "取得所有需求", description = "取得所有需求")
    @ApiResponse(responseCode = "200", description = "取得所有需求成功")
    public Map<String, Object> list(HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<DemandResponse> demands = demandService.findDemandsByUser(request);
            response.put("demands", demands);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "處理失敗");
        }
        return response;
    }
    
    // 查詢單一需求
    @GetMapping("/{id}")
    @Operation(summary = "取得單一需求", description = "根據ID取得需求")
    @ApiResponse(responseCode = "200", description = "取得需求成功")
    public DemandResponse getDemandById(@PathVariable Integer id) {
        return demandService.getDemandById(id);
    }

    // 新增需求
    @PostMapping("/add")
    @Operation(summary = "新增需求", description = "新增需求")
    @ApiResponse(responseCode = "200", description = "新增需求成功")
    public DemandResponse addDemand(@RequestBody DemandRequest demandRequest, HttpServletRequest request) {
        try {            
            DemandResponse demandResponse = demandService.addDemand(demandRequest, request);
            return demandResponse;
        } catch (Exception e) {
            // 記錄詳細錯誤資訊
            System.err.println("新增需求失敗: " + e.getMessage());
            e.printStackTrace();
            // 拋出包含原始錯誤資訊的異常
            throw new RuntimeException("新增需求失敗: " + e.getMessage(), e);
        }
    }

    // 編輯需求
    @PutMapping("/edit/{id}")
    @Operation(summary = "編輯需求", description = "編輯需求")
    @ApiResponse(responseCode = "200", description = "編輯需求成功")
    public DemandResponse editDemand(@PathVariable Integer id, @RequestBody DemandUpdate demandUpdate) {
        try {
            DemandResponse demandResponse = demandService.updateDemand(id, demandUpdate);
            return demandResponse;
        } catch (Exception e) {
            throw new RuntimeException("編輯需求失敗");
        }
    }

    // 刪除需求
    @DeleteMapping("/delete/{id}")
    @Operation(summary = "刪除需求", description = "刪除需求")
    @ApiResponse(responseCode = "200", description = "刪除需求成功")
    public MessageDTO deleteDemand(@PathVariable Integer id) {
        MessageDTO response = new MessageDTO();
        try {
            demandService.deleteDemand(id);
            response.setSuccess(true);
            response.setMessage("刪除成功");
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage(e.getMessage());
        }
        return response;
    }
}
