package com.gler.assignment.controller;

import com.gler.assignment.dto.ForecastRequest;
import com.gler.assignment.dto.ForecastResponse;
import com.gler.assignment.service.ForecastService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Forecast API", description = "API for weather forecast operations")
public class ForecastController {
    
    private static final Logger logger = LoggerFactory.getLogger(ForecastController.class);
    
    private final ForecastService forecastService;
    
    @Autowired
    public ForecastController(ForecastService forecastService) {
        this.forecastService = forecastService;
    }
    
    @PostMapping("/forcast")
    @Operation(summary = "Process weather forecast", description = "Calls external weather API and stores forecast data")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Forecast processed successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "502", description = "External API unreachable"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ForecastResponse> processForecast(@Valid @RequestBody ForecastRequest request) {
        
        logger.info("Received forecast request: temperature={}, humidity={}, windSpeed={}", 
                   request.getAddTemperature(), request.getAddHumidity(), request.getAddWindSpeed());
        
        ForecastResponse response = forecastService.processForecast(request);
        
        logger.info("Forecast processed successfully for date: {}", response.getRecordDate());
        return ResponseEntity.ok(response);
    }
}
