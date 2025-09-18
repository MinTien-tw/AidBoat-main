package com.example.AidLink.controller.frontend;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 前台頁面控制器
 * 處理前台的基本頁面路由
 */
@Controller
public class FrontendPageController {
	
	/**
	 * 前台首頁
	 */
	@GetMapping("/")
	public String home(Model model) {
		model.addAttribute("content", "index");
		return "common/layout/user_layout";
	}
} 