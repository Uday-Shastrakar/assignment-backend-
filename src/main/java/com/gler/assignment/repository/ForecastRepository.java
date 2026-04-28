package com.gler.assignment.repository;

import com.gler.assignment.entity.Forecast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ForecastRepository extends JpaRepository<Forecast, Long> {
    
    Optional<Forecast> findByRecordDate(LocalDate recordDate);
    
    List<Forecast> findByRecordDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT f FROM Forecast f WHERE f.recordDate = :date")
    Optional<Forecast> findForecastByDate(LocalDate date);
}
