package com.gler.assignment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;

public class ForecastRequest {
    
    @NotNull(message = "addTemprature is required")
    @JsonProperty("addTemprature")
    private Boolean addTemperature;
    
    @NotNull(message = "addHumidity is required")
    private Boolean addHumidity;
    
    @NotNull(message = "addWindSpeed is required")
    private Boolean addWindSpeed;
    
    public ForecastRequest() {}
    
    public ForecastRequest(Boolean addTemperature, Boolean addHumidity, Boolean addWindSpeed) {
        this.addTemperature = addTemperature;
        this.addHumidity = addHumidity;
        this.addWindSpeed = addWindSpeed;
    }
    
    public Boolean getAddTemperature() { return addTemperature; }
    public void setAddTemperature(Boolean addTemperature) { this.addTemperature = addTemperature; }
    
    public Boolean getAddHumidity() { return addHumidity; }
    public void setAddHumidity(Boolean addHumidity) { this.addHumidity = addHumidity; }
    
    public Boolean getAddWindSpeed() { return addWindSpeed; }
    public void setAddWindSpeed(Boolean addWindSpeed) { this.addWindSpeed = addWindSpeed; }
}
