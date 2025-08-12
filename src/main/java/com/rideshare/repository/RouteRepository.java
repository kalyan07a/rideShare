package com.rideshare.repository;

import com.rideshare.entity.Route;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface RouteRepository extends JpaRepository<Route, Long> {
    List<Route> findBySourceContainingAndDestinationContainingAndDepartureTimeAfter(
        String source, String destination, LocalDateTime departureTime);
    List<Route> findByDriverId(Long driverId);

    List<Route> findByDriverIdAndCompleted(Long driverId, boolean completed);
}