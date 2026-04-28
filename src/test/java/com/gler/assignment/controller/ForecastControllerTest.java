package com.gler.assignment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gler.assignment.dto.ForecastRequest;
import com.gler.assignment.dto.ForecastResponse;
import com.gler.assignment.service.ForecastService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBeanAdvice;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ForecastController.class)
class ForecastControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private ForecastService forecastService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Test
    void processForecast_WithValidRequest_ShouldReturnForecastResponse() throws Exception {
        
        ForecastRequest request = new ForecastRequest(true, true, true);
        ForecastResponse response = new ForecastResponse(20.5, 80.0, 10.2, LocalDate.now().toString());
        
        when(forecastService.processForecast(any(ForecastRequest.class))).thenReturn(response);
        
        
        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.max_temperature").value(20.5))
                .andExpect(jsonPath("$.max_humidity").value(80.0))
                .andExpect(jsonPath("$.max_wind_speed").value(10.2))
                .andExpect(jsonPath("$.record_date").exists());
    }
    
    @Test
    void processForecast_WithPartialRequest_ShouldReturnPartialResponse() throws Exception {
        
        ForecastRequest request = new ForecastRequest(true, false, true);
        ForecastResponse response = new ForecastResponse(20.5, null, 10.2, LocalDate.now().toString());
        
        when(forecastService.processForecast(any(ForecastRequest.class))).thenReturn(response);
        
        
        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.max_temperature").value(20.5))
                .andExpect(jsonPath("$.max_humidity").doesNotExist())
                .andExpect(jsonPath("$.max_wind_speed").value(10.2))
                .andExpect(jsonPath("$.record_date").exists());
    }
    
    @Test
    void processForecast_WithMissingFields_ShouldReturnBadRequest() throws Exception {
        
        String invalidRequest = "{\"addTemperature\": true}";
        
        
        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequest))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void processForecast_WithInvalidJson_ShouldReturnBadRequest() throws Exception {
        
        String invalidJson = "{invalid json}";
        
        
        mockMvc.perform(post("/api/v1/forcast")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}
