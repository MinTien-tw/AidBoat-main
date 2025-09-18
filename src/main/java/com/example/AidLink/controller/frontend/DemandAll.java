package com.example.AidLink.controller.frontend;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.AidLink.dto.demands.DemandResponse;
import com.example.AidLink.service.DemandService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

@RestController
@RequestMapping("/demand")
public class DemandAll {

    @Autowired
    private DemandService demandService;

    @GetMapping("/all")
    @Operation(summary = "取得所有需求", description = "取得所有需求")
    @ApiResponse(responseCode = "200", description = "取得所有需求成功")
    public List<DemandResponse> getAllDemands() {
        return demandService.findAllDemands();
    }
}
