package com.example.AidLink.dto.level;

import java.util.List;

public record LevelResponseDTO(
		List<LevelCreateDTO> list,
		boolean success,
		String message) {

}
