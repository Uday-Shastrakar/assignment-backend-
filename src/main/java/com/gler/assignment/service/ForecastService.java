package com.gler.assignment.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gler.assignment.dto.ForecastRequest;
import com.gler.assignment.dto.ForecastResponse;
import com.gler.assignment.entity.Forecast;
import com.gler.assignment.exception.BadRequestException;
import com.gler.assignment.exception.UpstreamException;
import com.gler.assignment.repository.ForecastRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class ForecastService {
    
    private static final Logger logger = LoggerFactory.getLogger(ForecastService.class);
    
    @Value("${weather.api.base-url}")
    private String weatherApiBaseUrl;
    
    @Value("${weather.api.timeout:5000}")
    private int apiTimeout;
    
    @Value("${weather.api.retries:2}")
    private int maxRetries;
    
    private final WebClient webClient;
    private final ForecastRepository forecastRepository;
    private final ObjectMapper objectMapper;
    
    @Autowired
    public ForecastService(WebClient webClient, ForecastRepository forecastRepository, ObjectMapper objectMapper) {
        this.webClient = webClient;
        this.forecastRepository = forecastRepository;
        this.objectMapper = objectMapper;
    }
    
    public ForecastResponse processForecast(ForecastRequest request) {
        if (request == null) {
            throw new BadRequestException("All request parameters (addTemprature, addHumidity, addWindSpeed) are required");
        }
        
        logger.info("Processing forecast request: temperature={}, humidity={}, windSpeed={}", 
                   request.getAddTemperature(), request.getAddHumidity(), request.getAddWindSpeed());
        
        if (request.getAddTemperature() == null || request.getAddHumidity() == null || request.getAddWindSpeed() == null) {
            throw new BadRequestException("All request parameters (addTemprature, addHumidity, addWindSpeed) are required");
        }
        
        try {
            String apiResponse = callWeatherApi();
            
            WeatherData weatherData = parseWeatherResponse(apiResponse);
            
            LocalDate today = LocalDate.now();
            Forecast forecast = new Forecast();
            forecast.setRecordDate(today);
            forecast.setAddTemperature(request.getAddTemperature());
            forecast.setAddHumidity(request.getAddHumidity());
            forecast.setAddWindSpeed(request.getAddWindSpeed());
            
            if (request.getAddTemperature()) {
                forecast.setMaxTemperature(weatherData.getMaxTemperature());
            }
            if (request.getAddHumidity()) {
                forecast.setMaxHumidity(weatherData.getMaxHumidity());
            }
            if (request.getAddWindSpeed()) {
                forecast.setMaxWindSpeed(weatherData.getMaxWindSpeed());
            }
            
            forecast = forecastRepository.save(forecast);
            logger.info("Forecast saved successfully with ID: {}", forecast.getId());
            
            ForecastResponse response = new ForecastResponse();
            response.setMaxTemperature(request.getAddTemperature() ? weatherData.getMaxTemperature() : null);
            response.setMaxHumidity(request.getAddHumidity() ? weatherData.getMaxHumidity() : null);
            response.setMaxWindSpeed(request.getAddWindSpeed() ? weatherData.getMaxWindSpeed() : null);
            response.setRecordDate(today.format(DateTimeFormatter.ISO_LOCAL_DATE));
            
            return response;
            
        } catch (WebClientResponseException e) {
            logger.error("External API error: status={}, body={}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new UpstreamException("Failed to connect to weather API: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Error processing forecast request", e);
            throw new UpstreamException("Error processing forecast: " + e.getMessage());
        }
    }
    
    private String callWeatherApi() {
        String url = String.format("%s?latitude=52.52&longitude=13.41&current=temperature_2m,wind_speed_10m&hourly=temperature_2m,relative_humidity_2m,wind_speed_10m", 
                                  weatherApiBaseUrl);
        
        logger.info("Calling weather API: {}", url);
        
        try {
            Mono<String> response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofMillis(apiTimeout))
                    .retry(maxRetries);
            
            return response.block();
            
        } catch (Exception e) {
            logger.error("Failed to call weather API after {} retries", maxRetries, e);
            throw new UpstreamException("Weather API is unreachable after " + maxRetries + " retries");
        }
    }
    
    private WeatherData parseWeatherResponse(String jsonResponse) {
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            
            WeatherData data = new WeatherData();
            
            JsonNode current = root.get("current");
            if (current != null) {
                if (current.has("temperature_2m")) {
                    data.setMaxTemperature(current.get("temperature_2m").asDouble());
                }
                if (current.has("wind_speed_10m")) {
                    data.setMaxWindSpeed(current.get("wind_speed_10m").asDouble());
                }
            }
            
            JsonNode hourly = root.get("hourly");
            if (hourly != null && hourly.has("relative_humidity_2m")) {
                JsonNode humidityArray = hourly.get("relative_humidity_2m");
                double maxHumidity = 0.0;
                for (JsonNode humidity : humidityArray) {
                    double value = humidity.asDouble();
                    if (value > maxHumidity) {
                        maxHumidity = value;
                    }
                }
                data.setMaxHumidity(maxHumidity);
            }
            
            logger.debug("Parsed weather data: temp={}, humidity={}, wind={}", 
                        data.getMaxTemperature(), data.getMaxHumidity(), data.getMaxWindSpeed());
            
            return data;
            
        } catch (Exception e) {
            logger.error("Failed to parse weather API response", e);
            throw new UpstreamException("Failed to parse weather API response");
        }
    }
    
    private static class WeatherData {
        private Double maxTemperature;
        private Double maxHumidity;
        private Double maxWindSpeed;
        
        public Double getMaxTemperature() { return maxTemperature; }
        public void setMaxTemperature(Double maxTemperature) { this.maxTemperature = maxTemperature; }
        
        public Double getMaxHumidity() { return maxHumidity; }
        public void setMaxHumidity(Double maxHumidity) { this.maxHumidity = maxHumidity; }
        
        public Double getMaxWindSpeed() { return maxWindSpeed; }
        public void setMaxWindSpeed(Double maxWindSpeed) { this.maxWindSpeed = maxWindSpeed; }
    }
}
