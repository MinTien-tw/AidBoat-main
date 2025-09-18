package com.example.AidLink.controller.frontend;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.AidLink.dto.level.LevelAdminDTO;
import com.example.AidLink.dto.level.LevelDTO;
import com.example.AidLink.dto.level.LevelUserDTO;
import com.example.AidLink.entity.Users;
import com.example.AidLink.service.LevelService;
import com.example.AidLink.service.UsersService;

import jakarta.servlet.http.HttpServletRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;


@RestController
@RequestMapping("/user/level")
public class FrontendLevelController {
	
	@Autowired
	private LevelService levelService;
	
	@Autowired
	private UsersService usersService;
	
	// 還要傳userID去後端
	@GetMapping("/find")
	public LevelUserDTO findReviewCountByUser(HttpServletRequest request) {
		UUID id = UUID.fromString((String) request.getAttribute("id"));
		Optional<Users> users = usersService.findUserById(id);
		Users user = users.get();
		
		return levelService.findReviewCountByUser(user);
	}
	
	
	@GetMapping
	public LevelAdminDTO findAllLevel() {
		List<LevelDTO> allLevel = levelService.findAllLevel();
		return new LevelAdminDTO(allLevel);
	}
	
}
