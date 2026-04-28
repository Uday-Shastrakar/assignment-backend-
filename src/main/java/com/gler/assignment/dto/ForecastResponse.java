package com.gler.assignment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ForecastResponse {
    
    @JsonProperty("max_temperature")
    private Double maxTemperature;
    
    @JsonProperty("max_humidity")
    private Double maxHumidity;
    
    @JsonProperty("max_wind_speed")
    private Double maxWindSpeed;
    
    @JsonProperty("record_date")
    private String recordDate;
    
    public ForecastResponse() {}
    
    public ForecastResponse(Double maxTemperature, Double maxHumidity, Double maxWindSpeed, String recordDate) {
        this.maxTemperature = maxTemperature;
        this.maxHumidity = maxHumidity;
        this.maxWindSpeed = maxWindSpeed;
        this.recordDate = recordDate;
    }
    
    public Double getMaxTemperature() { return maxTemperature; }
    public void setMaxTemperature(Double maxTemperature) { this.maxTemperature = maxTemperature; }
    
    public Double getMaxHumidity() { return maxHumidity; }
    public void setMaxHumidity(Double maxHumidity) { this.maxHumidity = maxHumidity; }
    
    public Double getMaxWindSpeed() { return maxWindSpeed; }
    public void setMaxWindSpeed(Double maxWindSpeed) { this.maxWindSpeed = maxWindSpeed; }
    
    public String getRecordDate() { return recordDate; }
    public void setRecordDate(String recordDate) { this.recordDate = recordDate; }
}
