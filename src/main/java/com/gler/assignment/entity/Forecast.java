package com.gler.assignment.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "forecasts")
public class Forecast {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;
    
    @Column(name = "max_temperature")
    private Double maxTemperature;
    
    @Column(name = "max_humidity")
    private Double maxHumidity;
    
    @Column(name = "max_wind_speed")
    private Double maxWindSpeed;
    
    @Column(name = "add_temperature", nullable = false)
    private Boolean addTemperature;
    
    @Column(name = "add_humidity", nullable = false)
    private Boolean addHumidity;
    
    @Column(name = "add_wind_speed", nullable = false)
    private Boolean addWindSpeed;
    
    public Forecast() {}
    
    public Forecast(LocalDate recordDate, Double maxTemperature, Double maxHumidity, Double maxWindSpeed,
                   Boolean addTemperature, Boolean addHumidity, Boolean addWindSpeed) {
        this.recordDate = recordDate;
        this.maxTemperature = maxTemperature;
        this.maxHumidity = maxHumidity;
        this.maxWindSpeed = maxWindSpeed;
        this.addTemperature = addTemperature;
        this.addHumidity = addHumidity;
        this.addWindSpeed = addWindSpeed;
    }
    
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public LocalDate getRecordDate() { return recordDate; }
    public void setRecordDate(LocalDate recordDate) { this.recordDate = recordDate; }
    
    public Double getMaxTemperature() { return maxTemperature; }
    public void setMaxTemperature(Double maxTemperature) { this.maxTemperature = maxTemperature; }
    
    public Double getMaxHumidity() { return maxHumidity; }
    public void setMaxHumidity(Double maxHumidity) { this.maxHumidity = maxHumidity; }
    
    public Double getMaxWindSpeed() { return maxWindSpeed; }
    public void setMaxWindSpeed(Double maxWindSpeed) { this.maxWindSpeed = maxWindSpeed; }
    
    public Boolean getAddTemperature() { return addTemperature; }
    public void setAddTemperature(Boolean addTemperature) { this.addTemperature = addTemperature; }
    
    public Boolean getAddHumidity() { return addHumidity; }
    public void setAddHumidity(Boolean addHumidity) { this.addHumidity = addHumidity; }
    
    public Boolean getAddWindSpeed() { return addWindSpeed; }
    public void setAddWindSpeed(Boolean addWindSpeed) { this.addWindSpeed = addWindSpeed; }
}
