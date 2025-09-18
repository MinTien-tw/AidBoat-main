package com.example.AidLink.service;

import java.sql.Date;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.AidLink.dto.demands.DemandRequest;
import com.example.AidLink.dto.demands.DemandResponse;
import com.example.AidLink.dto.demands.DemandUpdate;
import com.example.AidLink.entity.DemandItems;
import com.example.AidLink.entity.Demands;
import com.example.AidLink.entity.Items;
import com.example.AidLink.entity.Users;
import com.example.AidLink.repository.DemandItemsRepository;
import com.example.AidLink.repository.DemandsRepository;
import com.example.AidLink.repository.ItemsRepository;
import com.example.AidLink.repository.UsersRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;

@Service
public class DemandService {

    @Autowired
    private DemandsRepository demandsRepository;

    @Autowired
    private DemandItemsRepository demandItemsRepository;

    @Autowired
    private ItemsRepository itemsRepository;

    @Autowired
    private UsersRepository usersRepository;

    // 取得當前用戶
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

    // 轉換為 DemandResponse DTO
    private DemandResponse convertToDemandResponse(Demands demand) {
        DemandResponse demandResponse = new DemandResponse();
        demandResponse.setId(demand.getId());
        demandResponse.setTitle(demand.getTitle());
        demandResponse.setDescription(demand.getDescription());
        demandResponse.setStatus(demand.getStatus());
        demandResponse.setStart_date(demand.getStart_date());
        demandResponse.setEnd_date(demand.getEnd_date());
        demandResponse.setPerson(demand.getPerson());
        demandResponse.setPhone(demand.getPhone().toString());
        demandResponse.setEmail(demand.getEmail());
        demandResponse.setAddress(demand.getAddress());

        // 從 user.usersDetail.fullname 取得全名
        if (demand.getUser() != null && demand.getUser().getUsersDetail() != null) {
            demandResponse.setFullName(demand.getUser().getUsersDetail().getFullname());
        } else {
            demandResponse.setFullName("未知用戶"); // 預設值
        }

        if(demand.getImage() != null){
            String base64Image = Base64.getEncoder().encodeToString(demand.getImage());
            demandResponse.setImage(base64Image);
        }

        demandResponse.setCreatedAt(demand.getCreatedAt());
        demandResponse.setUpdatedAt(demand.getUpdatedAt());
        
        // 獲取 DemandItems 資料並轉換為 DTO
        if (demand.getDemandItems() != null && !demand.getDemandItems().isEmpty()) {
            List<DemandResponse.DemandItemResponse> demandItemResponses = new ArrayList<>();
            for (var demandItem : demand.getDemandItems()) {
                // 添加空值檢查，避免 NullPointerException
                if (demandItem != null && demandItem.getItem() != null) {
                    DemandResponse.DemandItemResponse itemResponse = new DemandResponse.DemandItemResponse();
                    itemResponse.setItemId(demandItem.getItem().getId());
                    itemResponse.setItemName(demandItem.getItem().getName());
                    itemResponse.setNeededQuantity(demandItem.getNeededQuantity());
                    itemResponse.setReceivedQuantity(demandItem.getReceivedQuantity());
                    itemResponse.setUnit(demandItem.getItem().getUnit());
                    demandItemResponses.add(itemResponse);
                }
            }
            demandResponse.setDemandItems(demandItemResponses);
        }
        
        return demandResponse;
    }

    // 查詢所有需求
    public List<DemandResponse> findAllDemands() {
        List<Demands> demands = demandsRepository.findAllWithUserDetails();
        List<DemandResponse> demandResponses = new ArrayList<>();
        for(Demands demand : demands){
            if(demand.isDeleted() == false && demand.getStatus() == true){
                demandResponses.add(convertToDemandResponse(demand));
            }
        }
        return demandResponses;
    }

    // 查詢當前用戶的所有需求
    public List<DemandResponse> findDemandsByUser(HttpServletRequest request) {
        Users user = getCurrentUser(request);

        // 使用正確的 Repository 方法根據用戶查詢需求
        List<Demands> demands = demandsRepository.findByUserAndIsDeletedFalse(user);
        
        List<DemandResponse> demandResponses = new ArrayList<>();
        for(Demands demand : demands){
            demandResponses.add(convertToDemandResponse(demand));
        }
        return demandResponses;
    }

    // 新增需求
    @Transactional
    public DemandResponse addDemand(DemandRequest demandCreate, HttpServletRequest request) {
        Users user = getCurrentUser(request);
        
        Demands demands = new Demands();
        demands.setUser(user);   
        demands.setTitle(demandCreate.getTitle());
        demands.setDescription(demandCreate.getDescription());
        demands.setStatus(demandCreate.getStatus());
        demands.setStart_date(Date.valueOf(demandCreate.getStart_date()));
        demands.setEnd_date(Date.valueOf(demandCreate.getEnd_date()));
        demands.setPerson(demandCreate.getPerson());
        demands.setPhone(demandCreate.getPhone());
        demands.setEmail(demandCreate.getEmail());
        demands.setAddress(demandCreate.getAddress());

        // 先保存 Demands 以獲得 ID
        Demands savedDemand = demandsRepository.save(demands);
        
        // 保存 DemandItems
        if (demandCreate.getDemandItems() != null && !demandCreate.getDemandItems().isEmpty()) {
            for(DemandRequest.DemandItemRequest item : demandCreate.getDemandItems()){
                // 根據 itemId 查找 Items 實體
                Items foundItem = itemsRepository.findById(item.getItemId())
                    .orElseThrow(() -> new EntityNotFoundException("找不到物資 ID: " + item.getItemId()));
                
                DemandItems demandItems = new DemandItems();
                demandItems.setDemands(savedDemand);
                demandItems.setItem(foundItem);
                demandItems.setNeededQuantity(item.getNeededQuantity());
                demandItems.setReceivedQuantity(0); // 初始接收數量為 0
                demandItemsRepository.save(demandItems);
            }
        }   

        if(demandCreate.getImage() != null && !demandCreate.getImage().trim().isEmpty()){
            try {
                if(demandCreate.getImage().contains(",")) {
                    savedDemand.setImage(Base64.getDecoder().decode(demandCreate.getImage().split(",")[1]));
                } else {
                    savedDemand.setImage(Base64.getDecoder().decode(demandCreate.getImage()));
                }
            } catch (Exception e) {
                savedDemand.setImage(null);
            }
        }else{
            savedDemand.setImage(null);
        }
        
        return convertToDemandResponse(savedDemand);
    }

    // 更新需求
    @Transactional
    public DemandResponse updateDemand(Integer id, DemandUpdate demandUpdate) {
        Demands demands = demandsRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("找不到該需求"));
        demands.setTitle(demandUpdate.getTitle());
        demands.setDescription(demandUpdate.getDescription());
        demands.setStatus(demandUpdate.getStatus());
        demands.setStart_date(Date.valueOf(demandUpdate.getStart_date()));
        demands.setEnd_date(Date.valueOf(demandUpdate.getEnd_date()));
        demands.setPerson(demandUpdate.getPerson());
        demands.setPhone(demandUpdate.getPhone());
        demands.setEmail(demandUpdate.getEmail());
        demands.setAddress(demandUpdate.getAddress());

        if(demandUpdate.getImage() != null && !demandUpdate.getImage().trim().isEmpty()){
            try {
                if(demandUpdate.getImage().contains(",")) {
                    demands.setImage(Base64.getDecoder().decode(demandUpdate.getImage().split(",")[1]));
                } else {
                    demands.setImage(Base64.getDecoder().decode(demandUpdate.getImage()));
                }
            } catch (Exception e) {
                demands.setImage(null);
            }
        }else{
            demands.setImage(null);
        }

        // 更新物資項目
        if(demandUpdate.getDemandItems() != null){
            // 1. 先刪除所有現有的物資項目
            List<DemandItems> existingItems = demandItemsRepository.findByDemandId(id);
            for(DemandItems item : existingItems){
                demandItemsRepository.delete(item);
            }
            
            // 2. 建立新的物資項目並收集到列表中
            List<DemandItems> newDemandItems = new ArrayList<>();
            for(DemandUpdate.DemandItemUpdate itemUpdate : demandUpdate.getDemandItems()){
                if(itemUpdate.getItemId() != null && itemUpdate.getItemId() > 0){
                    // 查找物資
                    Items item = itemsRepository.findById(itemUpdate.getItemId())
                        .orElseThrow(() -> new EntityNotFoundException("找不到物資 ID: " + itemUpdate.getItemId()));
                    
                    // 建立新的需求項目
                    DemandItems demandItem = new DemandItems();
                    demandItem.setDemands(demands);
                    demandItem.setItem(item);
                    demandItem.setNeededQuantity(itemUpdate.getNeededQuantity());
                    demandItem.setReceivedQuantity(0); // 新項目接收數量為 0
                    
                    // 保存到資料庫
                    demandItemsRepository.save(demandItem);
                    
                    // 添加到列表中
                    newDemandItems.add(demandItem);
                }
            }
            
            // 3. 手動設定 demandItems 關聯，確保 convertToDemandResponse 能正確處理
            demands.setDemandItems(newDemandItems);
        }

        // 保存需求
        demandsRepository.save(demands);
        
        // 直接返回當前記憶體中的資料，避免複雜查詢可能導致的問題
        return convertToDemandResponse(demands);
    }

    // 刪除需求
    @Transactional
    public void deleteDemand(Integer id) {
        // 當找不到 id 時，拋出 EntityNotFoundException
        Demands demand = demandsRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("找不到該需求"));
        demand.setDeleted(true);
        demandsRepository.save(demand);
    }

    // 查詢單一需求
    public DemandResponse getDemandById(Integer id) {
        Demands demand = demandsRepository.findByIdWithUserDetails(id)
            .orElseThrow(() -> new EntityNotFoundException("找不到該需求"));
        if(demand.isDeleted()){
            throw new RuntimeException("該需求已經被刪除");
        }
        return convertToDemandResponse(demand);
    }
    
    // 查詢所有需求
    public List<DemandResponse> getAllDemand() {
    	 // 從資料庫查所有 isDeleted 為 false 的需求，包含用戶詳細資訊
    	List<Demands> allDemand = demandsRepository.findAllWithUserDetails();
    	List<DemandResponse>  demandResponse = new ArrayList<>();
    	
    	for (Demands demands : allDemand) {
			demandResponse.add(convertToDemandResponse(demands));
    	}
    	return demandResponse;
    }
    
}
