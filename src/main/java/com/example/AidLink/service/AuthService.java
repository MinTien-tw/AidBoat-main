package com.example.AidLink.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.example.AidLink.entity.Users;
import com.example.AidLink.entity.UsersDetail;
import com.example.AidLink.repository.UsersDetailsRepository;
import com.example.AidLink.repository.UsersRepository;

import jakarta.transaction.Transactional;

@Service
public class AuthService {

   @Autowired
   private UsersRepository userRepo;

   @Autowired
   private UsersDetailsRepository detailRepo;

   @Autowired
   private PasswordEncoder pwdEncoder;

   /**
    * 處理 一般民眾 註冊，強制設定角色為 "USER"
    */
   @Transactional 
   public Users registerUser(String account, String password, String fullname, String email, String phone
           ) {
       // 1. 業務邏輯驗證：檢查帳號是否重複
       if (userRepo.findByaccount(account) != null) {
           throw new IllegalArgumentException("帳號已存在，請選擇其他帳號。");
       }
       // TODO: 其他必要的驗證，例如：email 格式、密碼強度等

       // 2. 創建 Users 實體並賦值
       Users newUser = new Users();
       newUser.setAccount(account);
       newUser.setPassword(pwdEncoder.encode(password)); // 密碼加密
       newUser.setRole("USER");
       newUser.setStatus(true); 

       Users savedUser = userRepo.save(newUser); // 保存後會返回帶有 ID 的實體

       // 4. 創建 UsersDetail 實體並賦值 
       UsersDetail usersDetail = new UsersDetail();
       usersDetail.setUsers(savedUser);
       usersDetail.setFullname(fullname);
       usersDetail.setEmail(email); // 將 email 存到 UsersDetail
       usersDetail.setPhone(phone);

       // 5. 儲存 UsersDetail 實體
       detailRepo.save(usersDetail);
       savedUser.setUsersDetail(usersDetail);

       return savedUser; // 返回完整註冊的用戶物件
   }

   /**
    * 處理 慈善團體 註冊 ，強制設定角色為 "CHARITY"
    */
   @Transactional
   public Users registerCharity(String account, String pwd, String fullname, String email, String userNo, String phone,
           String address, String biotext, String filePath, byte[] picture, String groupname) {
       // 檢查帳號是否重複
       if (userRepo.findByaccount(account) != null) {
           throw new IllegalArgumentException("帳號已存在，請選擇其他帳號。");
       }
       // TODO: 更多的驗證，email 格式、密碼強度等

       //  Users 實體並設定值
       Users newUser = new Users();
       newUser.setAccount(account);
       newUser.setPassword(pwdEncoder.encode(pwd)); // 密碼加密
       newUser.setRole("CHARITY");// **核心：在這裡強制設定角色為 "CHARITY"**
       newUser.setStatus(true); // 預設為啟用狀態

       Users savedUser = userRepo.save(newUser); // 保存後會返回帶有 ID 的實體

       // UsersDetail 實體並設定值 (詳細信息)
       UsersDetail usersDetail = new UsersDetail();
       usersDetail.setUsers(savedUser);
       usersDetail.setFullname(fullname);
       usersDetail.setEmail(email);
       usersDetail.setPhone(phone);
       usersDetail.setAddress(address);
       usersDetail.setFilePath(filePath);
       usersDetail.setBiotext(biotext);
       usersDetail.setNo(userNo);
       usersDetail.setPicture(picture);
       usersDetail.setGroupname(groupname);
       detailRepo.save(usersDetail);
       
       savedUser.setUsersDetail(usersDetail);

       return savedUser; 
   }
}
