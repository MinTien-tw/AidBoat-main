package com.example.AidLink.controller.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.AidLink.entity.Users;
import com.example.AidLink.entity.UsersDetail;
import com.example.AidLink.service.UsersService;
import com.example.AidLink.dto.MessageDTO;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/charity")
public class CharityProfileController {

    @Autowired
    private UsersService usersService;

    /**
     * 取得慈善團體個人資料
     */
    @GetMapping("/profile/{userId}")
    public ResponseEntity<MessageDTO> getProfile(@PathVariable String userId) {
        MessageDTO messageDTO = new MessageDTO();
        
        try {
            UUID userUuid = UUID.fromString(userId);
            var userOpt = usersService.findUserById(userUuid);
            
            if (userOpt.isEmpty()) {
                messageDTO.setSuccess(false);
                messageDTO.setMessage("用戶不存在");
                return ResponseEntity.notFound().build();
            }
            
            Users user = userOpt.get();
            
            // 檢查用戶角色
            if (!"CHARITY".equals(user.getRole())) {
                messageDTO.setSuccess(false);
                messageDTO.setMessage("此 API 僅供慈善團體使用");
                return ResponseEntity.badRequest().body(messageDTO);
            }
            
            UsersDetail userDetail = user.getUsersDetail();
            if (userDetail == null) {
                messageDTO.setSuccess(false);
                messageDTO.setMessage("用戶詳細資料不存在");
                return ResponseEntity.badRequest().body(messageDTO);
            }
            
            // 準備回傳資料
            Map<String, Object> profileData = new HashMap<>();
            profileData.put("fullname", userDetail.getFullname());
            profileData.put("email", userDetail.getEmail());
            profileData.put("phone", userDetail.getPhone());
            profileData.put("address", userDetail.getAddress());
            profileData.put("no", userDetail.getNo());
            profileData.put("biotext", userDetail.getBiotext());
            
            // 處理圖片資料
            if (userDetail.getPicture() != null && userDetail.getPicture().length > 0) {
                String base64Image = Base64.getEncoder().encodeToString(userDetail.getPicture());
                profileData.put("picture", "data:image/jpeg;base64," + base64Image);
            } else {
                profileData.put("picture", null);
            }
            
            messageDTO.setSuccess(true);
            messageDTO.setMessage("取得個人資料成功");
            messageDTO.setData(profileData);
            
            return ResponseEntity.ok(messageDTO);
            
        } catch (IllegalArgumentException e) {
            messageDTO.setSuccess(false);
            messageDTO.setMessage("無效的用戶 ID 格式");
            return ResponseEntity.badRequest().body(messageDTO);
        } catch (Exception e) {
            messageDTO.setSuccess(false);
            messageDTO.setMessage("取得個人資料失敗：" + e.getMessage());
            return ResponseEntity.internalServerError().body(messageDTO);
        }
    }

    /**
     * 更新慈善團體個人資料
     */
    @PutMapping("/profile/{userId}")
    public ResponseEntity<MessageDTO> updateProfile(
            @PathVariable String userId,
            @RequestParam("fullname") String fullname,
            @RequestParam("email") String email,
            @RequestParam("phone") String phone,
            @RequestParam(value = "address", required = false) String address,
            @RequestParam(value = "no", required = false) String no,
            @RequestParam(value = "biotext", required = false) String biotext,
            @RequestParam(value = "picture", required = false) MultipartFile picture) {
        
        MessageDTO messageDTO = new MessageDTO();
        
        try {
            UUID userUuid = UUID.fromString(userId);
            var userOpt = usersService.findUserById(userUuid);
            
            if (userOpt.isEmpty()) {
                messageDTO.setSuccess(false);
                messageDTO.setMessage("用戶不存在");
                return ResponseEntity.notFound().build();
            }
            
            Users user = userOpt.get();
            
            // 檢查用戶角色
            if (!"CHARITY".equals(user.getRole())) {
                messageDTO.setSuccess(false);
                messageDTO.setMessage("此 API 僅供慈善團體使用");
                return ResponseEntity.badRequest().body(messageDTO);
            }
            
            UsersDetail userDetail = user.getUsersDetail();
            if (userDetail == null) {
                messageDTO.setSuccess(false);
                messageDTO.setMessage("用戶詳細資料不存在");
                return ResponseEntity.badRequest().body(messageDTO);
            }
            
            // 更新資料
            userDetail.setFullname(fullname);
            userDetail.setEmail(email);
            userDetail.setPhone(phone);
            
            if (address != null) {
                userDetail.setAddress(address);
            }
            if (no != null) {
                userDetail.setNo(no);
            }
            if (biotext != null) {
                userDetail.setBiotext(biotext);
            }
            
            // 處理圖片上傳
            if (picture != null && !picture.isEmpty()) {
                try {
                    // 驗證檔案類型
                    String contentType = picture.getContentType();
                    if (contentType == null || !contentType.startsWith("image/")) {
                        messageDTO.setSuccess(false);
                        messageDTO.setMessage("請上傳有效的圖片檔案");
                        return ResponseEntity.badRequest().body(messageDTO);
                    }
                    
                    // 直接儲存圖片資料到資料庫
                    byte[] imageData = picture.getBytes();
                    userDetail.setPicture(imageData);
                    
                } catch (Exception e) {
                    messageDTO.setSuccess(false);
                    messageDTO.setMessage("圖片處理失敗：" + e.getMessage());
                    return ResponseEntity.internalServerError().body(messageDTO);
                }
            }
            
            // 儲存更新
            usersService.updateUserDetail(userDetail);
            
            messageDTO.setSuccess(true);
            messageDTO.setMessage("個人資料更新成功");
            messageDTO.setData(null);
            
            return ResponseEntity.ok(messageDTO);
            
        } catch (IllegalArgumentException e) {
            messageDTO.setSuccess(false);
            messageDTO.setMessage("無效的用戶 ID 格式");
            return ResponseEntity.badRequest().body(messageDTO);
        } catch (Exception e) {
            messageDTO.setSuccess(false);
            messageDTO.setMessage("更新個人資料失敗：" + e.getMessage());
            return ResponseEntity.internalServerError().body(messageDTO);
        }
    }

    /**
     * 取得慈善團體圖片
     */
    @GetMapping("/image/{userId}")
    public ResponseEntity<byte[]> getProfileImage(@PathVariable String userId) {
        try {
            UUID userUuid = UUID.fromString(userId);
            var userOpt = usersService.findUserById(userUuid);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Users user = userOpt.get();
            
            // 檢查用戶角色
            if (!"CHARITY".equals(user.getRole())) {
                return ResponseEntity.badRequest().build();
            }
            
            UsersDetail userDetail = user.getUsersDetail();
            if (userDetail == null || userDetail.getPicture() == null || userDetail.getPicture().length == 0) {
                // 返回預設圖片或 404
                return ResponseEntity.notFound().build();
            }
            
            // 返回圖片資料
            byte[] imageData = userDetail.getPicture();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_JPEG); // 預設為 JPEG
            headers.setContentLength(imageData.length);
            headers.set("Content-Disposition", "inline; filename=\"profile_" + userId + ".jpg\"");
            
            return new ResponseEntity<>(imageData, headers, HttpStatus.OK);
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
