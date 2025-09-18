//package com.example.AidLink.controller.admin;
//
//import java.util.UUID;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PostMapping;
//import java.util.Optional;
//import com.example.AidLink.entity.Users;
//import com.example.AidLink.entity.UsersDetail;
//import com.example.AidLink.service.AuthService;
//import com.example.AidLink.service.UsersService;
//
//import jakarta.servlet.http.HttpSession;
//
//
//@Controller
//public class AdminController {
//
//	@Autowired
//	private UsersService userService;
//
//	@Autowired
//	private AuthService authService;
//
//	//慈善團體註冊頁面
//	@GetMapping("/register/charity")
//	public String showCharityRegisterForm() {
//		return "admin/auth/register"; 
//	}
//	
//	
//	//慈善團體註冊表單
//	@PostMapping("/auth/register/charity")
//	public String addCharity(String account, String pwd, String fullname, String email, String userNo, String phone, String address, Model model) {
//		
//		Users usersByAccount = userService.findUsersByAccount(account);
//		
//		if(usersByAccount != null) {
//			model.addAttribute("errorMsg", "此帳號已經被使用");
//		}else {
//			authService.registerCharity(account, pwd, fullname, email, userNo, phone, address);
//			model.addAttribute("registerOK", "註冊成功");
//		}
//		
//		return "frontend/users/select_role";
//	}
//
//	//慈善團體登入頁面
//	@GetMapping("/admin/login")
//	public String adminLogin() {
//		return "admin/auth/admin_login";
//	}
//
//	//慈善團體登入表單
//	@PostMapping("/admin/loginPost")
//	public String loginUserPost(String account, String pwd, HttpSession httpSession, Model model) {
//
//		Users checkLogin = userService.checkLogin(account, pwd);
//
//		if (checkLogin != null) {
//			// 登入成功，設定 Session
//			httpSession.setAttribute("loginUserId", checkLogin.getId());
//			httpSession.setAttribute("loginAccount", checkLogin.getAccount());
//			httpSession.setAttribute("loginUserRole", checkLogin.getUser_role());
//
//			model.addAttribute("okMsg", "登入成功");
//
//			// 根據 user_role 判斷導向
//			if ("USER".equals(checkLogin.getUser_role())) {
//				// 如果是普通使用者，導向前台首頁
//				return "redirect:/";
//			} else if ("CHARITY".equals(checkLogin.getUser_role())) {
//				// 如果是慈善團體 (管理員角色)，導向後台管理儀表板
//				return "redirect:/admin/dashboard"; // 導向後台入口
//			} else {
//				System.err.println("未定義的使用者角色: " + checkLogin.getUser_role() + "，導向預設頁面。");
//				return "redirect:/"; // 預設導向前台首頁
//			}
//		} else {
//			model.addAttribute("errMsg", "帳號密碼錯誤，請重新輸入");
//			// 登入失敗後直接返回登入頁面，不使用重定向
//			return "admin/auth/admin_login";
//		}
//		
//	}
//
//	//慈善團體儀表板頁面
//	@GetMapping("/admin/dashboard")
//	public String adminDashboard(Model model) {
//		model.addAttribute("content", "admin/dashboard/index");
//		return "common/layout/admin_layout";
//	}
//
//	//慈善團體個人資料頁面
//	@GetMapping("/admin/profile")
//	public String adminProfile(Model model, HttpSession httpSession) {
//		UUID loginUserId = (UUID) httpSession.getAttribute("loginUserId");
//		
//		if (loginUserId != null) {
//			Optional<Users> userOpt = userService.findUserById(loginUserId);
//			if (userOpt.isPresent()) {
//				Users user = userOpt.get();
//				// TODO: 需要實作 findUsersDetailById 方法
//				// UsersDetail userDetail = userService.findUsersDetailById(loginUserId);
//				
//				model.addAttribute("user", user);
//				// model.addAttribute("userDetail", userDetail);
//				model.addAttribute("content", "admin/auth/profile");
//				return "common/layout/admin_layout";
//			}
//		}
//		return "redirect:/admin/login";
//	}
//
//	//慈善團體個人資料編輯頁面
//	@GetMapping("/admin/profile/edit")
//	public String adminProfileEdit(Model model, HttpSession httpSession) {
//		UUID loginUserId = (UUID) httpSession.getAttribute("loginUserId");
//		
//		if (loginUserId != null) {
//			Optional<Users> userOpt = userService.findUserById(loginUserId);
//			if (userOpt.isPresent()) {
//				Users user = userOpt.get();
//				// TODO: 需要實作 findUsersDetailById 方法
//				// UsersDetail userDetail = userService.findUsersDetailById(loginUserId);
//				
//				model.addAttribute("user", user);
//				// model.addAttribute("userDetail", userDetail);
//				model.addAttribute("content", "admin/auth/profile_edit");
//				return "common/layout/admin_layout";
//			}
//		}
//		return "redirect:/admin/login";
//	}
//
//	//慈善團體個人資料更新
//	@PostMapping("/admin/profile/edit")
//	public String updateAdminProfile(String fullname, String email, String phone, String userNo, String address, Model model, HttpSession httpSession) {
//		UUID loginUserId = (UUID) httpSession.getAttribute("loginUserId");
//		
//		if (loginUserId != null) {
//			Optional<Users> userOpt = userService.findUserById(loginUserId);
//			if (userOpt.isPresent()) {
//				Users user = userOpt.get();
//				// TODO: 需要實作 findUsersDetailById 和 updateUsers 方法
//				// UsersDetail userDetail = userService.findUsersDetailById(loginUserId);
//				
//				// if (user != null && userDetail != null) {
//				// 	user.setFullname(fullname);
//				// 	user.setEmail(email);
//				// 	userDetail.setPhone(phone);
//				// 	userDetail.setUserNo(userNo);
//				// 	userDetail.setAddress(address);
//				// 	
//				// 	userService.updateUsers(user);
//				// 	userService.updateUsersDetail(userDetail);
//				// 	
//				// 	model.addAttribute("okMsg", "個人資料更新成功");
//				// }
//				
//				model.addAttribute("user", user);
//				// model.addAttribute("userDetail", userDetail);
//				model.addAttribute("content", "admin/auth/profile");
//				return "common/layout/admin_layout";
//			}
//		}
//		return "redirect:/admin/login";
//	}
//
//	//慈善團體登出
//	@GetMapping("/admin/logout")
//	public String adminlogout(HttpSession httpSession) {
//		httpSession.invalidate();
//		return "redirect:/admin/login";
//	}
//} 