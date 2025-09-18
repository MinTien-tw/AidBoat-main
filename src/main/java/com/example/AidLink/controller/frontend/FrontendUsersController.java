package com.example.AidLink.controller.frontend;

import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.AidLink.dto.user.ProfileResponse;
import com.example.AidLink.entity.Users;
import com.example.AidLink.entity.UsersDetail;
import com.example.AidLink.service.UsersService;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/user/profile")
public class FrontendUsersController {
	
	@Autowired
	private UsersService userService;
	
	//用戶詳細資料頁面
	@GetMapping("/")
	public ProfileResponse userProfile(HttpServletRequest request) {
		UUID id = UUID.fromString((String) request.getAttribute("id"));
		Optional<Users> users = userService.findUserById(id);
		Users user = users.get();
		UsersDetail userDetail = user.getUsersDetail();
		return new ProfileResponse(
				user.getAccount(),
				userDetail.getCreatedAt(),
				userDetail.getFullname(),
				userDetail.getEmail(),
				userDetail.getPhone(),
				userDetail.getPicture(),
				userDetail.getAddress()) ;
	}
	
}




















//package com.example.AidLink.controller.frontend;
//
//import java.util.UUID;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//
//import com.example.AidLink.entity.Users;
//import com.example.AidLink.entity.UsersDetail;
//import com.example.AidLink.service.AuthService;
//import com.example.AidLink.service.UsersService;
//import java.util.Optional;
//import jakarta.servlet.http.HttpSession;
//
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.ModelAttribute;
//import org.springframework.web.servlet.mvc.support.RedirectAttributes;
//
///**
// * 前台用戶控制器
// * 處理一般用戶的註冊、登入、個人資料等功能
// */
//@Controller
//public class FrontendUsersController {
//	
//	@Autowired
//	private UsersService userService;
//	
//	@Autowired
//	private AuthService authService;
//	
//	/**
//	 * 顯示一般民眾註冊頁面
//	 */
//	@GetMapping("/register/user")
//	public String showUserRegisterForm() {
//		return "frontend/auth/user_register"; 
//	}
//	
//	/**
//	 * 一般使用者註冊表單
//	 */
//	@PostMapping("/auth/register/user")
//	public String addUserPost(String account, String pwd, String fullname, String email, String phone, String address, Model model) {
//		
//		Users usersByAccount = userService.findUsersByAccount(account);
//		
//		if(usersByAccount != null) {
//			model.addAttribute("errorMsg", "此帳號已經被使用");
//		}else {
//			authService.registerUser(account, pwd, fullname, email, phone, address);
//			model.addAttribute("registerOK", "註冊成功");
//		}
//		return "common/auth/select_role";
//	}
//	
//	/**
//	 * 角色選擇頁面
//	 */
//	@GetMapping("/register/select_role")
//    public String showRegisterRoleSelection() {
//        return "common/auth/select_role"; 
//    }
//
//	/**
//	 * 一般使用者登入表單
//	 */
//	@PostMapping("/users/loginPost")
//	public String loginUserPost(String account, String pwd, HttpSession httpSession, Model model) {
//		
//		Users checkLogin = userService.checkLogin(account, pwd);
//		
//		if (checkLogin != null) {
//	        // 登入成功，設定 Session
//	        httpSession.setAttribute("loginUserId", checkLogin.getId());
//	        httpSession.setAttribute("loginAccount", checkLogin.getAccount());
//	        httpSession.setAttribute("loginUserRole", checkLogin.getUser_role()); 
//
//	        model.addAttribute("okMsg", "登入成功");
//
//	        // 根據 user_role 判斷導向
//	        if ("USER".equals(checkLogin.getUser_role())) {
//	            // 如果是普通使用者，導向前台首頁或使用者儀表板
//	            return "redirect:/"; 
//	        } else if ("CHARITY".equals(checkLogin.getUser_role())) {
//	            // 如果是慈善團體 (管理員角色)，導向後台管理儀表板
//	            return "redirect:/admin/dashboard"; // 修正路徑
//	        } else {
//	            System.err.println("未定義的使用者角色: " + checkLogin.getUser_role() + "，導向預設頁面。");
//	            return "redirect:/"; // 預設導向前台首頁
//	        }
//	    } else {
//	        model.addAttribute("errMsg", "帳號密碼錯誤，請重新輸入");
//	        // 登入失敗後通常會導回登入頁面，讓使用者重新輸入
//	        return "frontend/auth/user_login"; 
//	    }
//	}
//	
//	/**
//	 * 一般使用者登入頁面
//	 */
//	@GetMapping("/user/login")
//	public String loginUser() {
//		return "frontend/auth/user_login";
//	}
//	
//	/**
//	 * 登入選擇頁面
//	 */
//	@GetMapping("/loginSelect")
//	public String loginSelect() {
//		return "common/auth/login_select";
//	}
//	
//	//用戶詳細資料頁面 管理員看
//	@GetMapping("/user/detail")
//	public String userDetail(Model model, HttpSession httpSession, UUID id) {
//		Optional<UsersDetail> userOpt = userService.findUsersDetailById(id);
//		if (userOpt.isPresent()) {
//			UsersDetail userDetail = userOpt.get();
//			model.addAttribute("userDetail", userDetail);
//		}
//		model.addAttribute("content", "frontend/users/user_detail");
//		return "common/layout/user_layout";
//	}
//	
//	//用戶詳細資料頁面
//	@GetMapping("/user/profile")
//	public String userProfile(Model model, HttpSession httpSession) {
//		UUID loginUserId = (UUID) httpSession.getAttribute("loginUserId");
//		
//		if (loginUserId != null) {
//			Optional<UsersDetail> userOpt = userService.findUsersDetailById(loginUserId);
//			if (userOpt.isPresent()) {
//				UsersDetail userDetail = userOpt.get();
//				model.addAttribute("userDetail", userDetail);
//			}
//		}
//		model.addAttribute("content", "frontend/users/user_profile");
//		return "common/layout/user_layout";
//	}
//	
//	//用戶個人資料編輯頁面
//	@GetMapping("/user/profile/edit")
//	public String userProfileEdit(Model model, HttpSession httpSession) {
//		UUID loginUserId = (UUID) httpSession.getAttribute("loginUserId");
//		
//		if (loginUserId != null) {
//			Optional<UsersDetail> userOpt = userService.findUsersDetailById(loginUserId);
//			if (userOpt.isPresent()) {
//				UsersDetail userDetail = userOpt.get();
//				model.addAttribute("userDetail", userDetail);
//			}
//		}
//		model.addAttribute("content", "frontend/users/user_profileEdit");
//		return "common/layout/user_layout";
//	}
//	
//	//更新用戶個人資料
//	@PostMapping("/user/profile/update")
//	public String updateUserProfile(@ModelAttribute UsersDetail userDetail, 
//								   HttpSession httpSession, 
//								   RedirectAttributes redirectAttributes) {
//		UUID loginUserId = (UUID) httpSession.getAttribute("loginUserId");
//		
//		if (loginUserId != null) {
//			try {
//				// 設定用戶ID
//				userDetail.setId(loginUserId);
//				
//				// 更新用戶詳細資料
//				userService.updateUserDetail(userDetail);
//				
//				redirectAttributes.addFlashAttribute("successMsg", "個人資料更新成功！");
//				return "redirect:/user/profile";
//			} catch (Exception e) {
//				redirectAttributes.addFlashAttribute("errorMsg", "更新失敗：" + e.getMessage());
//				return "redirect:/user/profile/edit";
//			}
//		} else {
//			redirectAttributes.addFlashAttribute("errorMsg", "請先登入");
//			return "redirect:/user/login";
//		}
//	}
//
//	/**
//	 * 用戶登出
//	 */
//	@GetMapping("/logout")
//	public String userlogout(HttpSession httpSession) {
//		httpSession.invalidate();
//		return "redirect:/";
//	}
//} 