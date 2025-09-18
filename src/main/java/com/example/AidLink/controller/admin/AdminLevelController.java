package com.example.AidLink.controller.admin;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.AidLink.dto.level.LevelAdminDTO;
import com.example.AidLink.dto.level.LevelCreateDTO;
import com.example.AidLink.dto.level.LevelDTO;
import com.example.AidLink.dto.level.LevelResponseDTO;
import com.example.AidLink.service.LevelService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;


@RestController
@RequestMapping("/admin/level")
public class AdminLevelController {

	@Autowired
	private LevelService levelService;

	@GetMapping
	public LevelAdminDTO findAllLevel() {
		List<LevelDTO> allLevel = levelService.findAllLevel();

		return new LevelAdminDTO(allLevel);
	}

	@PostMapping("/add")
	public LevelResponseDTO createLevel(@RequestPart("json") LevelCreateDTO levelCreateDTO,
			@RequestPart(value = "photo", required = false) MultipartFile photo) {
		try {
			levelService.createLevel(levelCreateDTO, photo);
			return new LevelResponseDTO(null, true, "新增成功");
		} catch (Exception e) {
			return new LevelResponseDTO(null, false, "新增失敗");
		}
	}
	
	@PutMapping("/{id}")
	public LevelResponseDTO updateLevel(@PathVariable("id") Integer levelId,
			@RequestPart("json") LevelCreateDTO levelCreateDTO,
			@RequestPart(value = "photo", required = false) MultipartFile photo) {
		try {
			levelService.updateLevel(levelId, levelCreateDTO, photo);
			return new LevelResponseDTO(null, true, "修改成功");
		} catch (Exception e) {
			return new LevelResponseDTO(null, false,"修改失敗");		
		}
	}
	
	
	@GetMapping("/{id}")
	public LevelResponseDTO deleteLevel(@PathVariable("id") Integer levelId) {
		try {
			levelService.deleteLevel(levelId);
			return new LevelResponseDTO(null,true,"刪除成功");
		} catch (Exception e) {
			return new LevelResponseDTO(null,false,"刪除過程中發生錯誤: " + e.getMessage());
		}
	}
	

}
