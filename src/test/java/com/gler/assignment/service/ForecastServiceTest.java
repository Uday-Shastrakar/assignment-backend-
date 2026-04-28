package com.gler.assignment.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gler.assignment.dto.ForecastRequest;
import com.gler.assignment.dto.ForecastResponse;
import com.gler.assignment.entity.Forecast;
import com.gler.assignment.exception.BadRequestException;
import com.gler.assignment.exception.UpstreamException;
import com.gler.assignment.repository.ForecastRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ForecastServiceTest {
    
    @Mock
    private WebClient webClient;
    
    @Mock
    private ForecastRepository forecastRepository;
    
    @Mock
    private ObjectMapper objectMapper;
    
    @SuppressWarnings("rawtypes")
    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;
    
    @Mock
    private WebClient.ResponseSpec responseSpec;
    
    @InjectMocks
    private ForecastService forecastService;
    
    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(forecastService, "weatherApiBaseUrl", "https://api.open-meteo.com/v1/forecast");
        ReflectionTestUtils.setField(forecastService, "apiTimeout", 5000);
        ReflectionTestUtils.setField(forecastService, "maxRetries", 2);
    }
    
    @Test
    void processForecast_WithNullRequest_ShouldThrowBadRequestException() {
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            forecastService.processForecast(null);
        });
        
        assertTrue(exception.getMessage().contains("All request parameters are required"));
    }
    
    @Test
    void processForecast_WithNullFields_ShouldThrowBadRequestException() {
        ForecastRequest request = new ForecastRequest();
        request.setAddTemperature(null);
        request.setAddHumidity(true);
        request.setAddWindSpeed(true);
        
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            forecastService.processForecast(request);
        });
        
        assertTrue(exception.getMessage().contains("All request parameters are required"));
    }
    
    @Test
    @SuppressWarnings("unchecked")
    void processForecast_WithValidRequest_ShouldReturnForecastResponse() {
        
        ForecastRequest request = new ForecastRequest(true, true, true);
        String mockApiResponse = "{\"current\":{\"temperature_2m\":20.5,\"wind_speed_10m\":10.2},\"hourly\":{\"relative_humidity_2m\":[60,65,70,75,80]}}";
        
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(mockApiResponse));
        
        when(forecastRepository.save(any(Forecast.class))).thenAnswer(invocation -> {
            Forecast forecast = invocation.getArgument(0);
            forecast.setId(1L);
            return forecast;
        });
        
        
        ForecastResponse response = forecastService.processForecast(request);
        
        
        assertNotNull(response);
        assertEquals(20.5, response.getMaxTemperature());
        assertEquals(80.0, response.getMaxHumidity());
        assertEquals(10.2, response.getMaxWindSpeed());
        assertEquals(LocalDate.now().toString(), response.getRecordDate());
        
        verify(forecastRepository).save(any(Forecast.class));
    }
    
    @Test
    @SuppressWarnings("unchecked")
    void processForecast_WithPartialRequest_ShouldReturnOnlyRequestedFields() {
        ForecastRequest request = new ForecastRequest(true, false, true);
        String mockApiResponse = "{\"current\":{\"temperature_2m\":20.5,\"wind_speed_10m\":10.2},\"hourly\":{\"relative_humidity_2m\":[60,65,70,75,80]}}";
        
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(mockApiResponse));
        
        when(forecastRepository.save(any(Forecast.class))).thenAnswer(invocation -> {
            Forecast forecast = invocation.getArgument(0);
            forecast.setId(1L);
            return forecast;
        });
        
        
        ForecastResponse response = forecastService.processForecast(request);
        
        
        assertNotNull(response);
        assertEquals(20.5, response.getMaxTemperature());
        assertNull(response.getMaxHumidity());
        assertEquals(10.2, response.getMaxWindSpeed());
        assertEquals(LocalDate.now().toString(), response.getRecordDate());
    }
    
    @Test
    @SuppressWarnings("unchecked")
    void processForecast_WithWebClientException_ShouldThrowUpstreamException() {
        ForecastRequest request = new ForecastRequest(true, true, true);
        
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.error(new RuntimeException("Connection timeout")));
        
        UpstreamException exception = assertThrows(UpstreamException.class, () -> {
            forecastService.processForecast(request);
        });
        
        assertTrue(exception.getMessage().contains("Weather API is unreachable"));
    }
}
