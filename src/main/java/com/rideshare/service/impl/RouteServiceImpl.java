package com.rideshare.service.impl;

import com.rideshare.entity.Route;
import com.rideshare.entity.User;
import com.rideshare.exception.UnauthorizedAccessException;
import com.rideshare.repository.RouteRepository;
import com.rideshare.service.RouteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class RouteServiceImpl implements RouteService {
    private final RouteRepository routeRepository;
    
    public RouteServiceImpl(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }
    
    @Override
    public Route addRoute(User driver, String source, String destination, 
                        LocalDateTime departureTime, int seats) {
        if (!"DRIVER".equals(driver.getRole())) {
            throw new UnauthorizedAccessException("Only drivers can add routes");
        }
        
        Route route = new Route();
        route.setDriver(driver);
        route.setSource(source);
        route.setDestination(destination);
        route.setDepartureTime(departureTime);
        route.setAvailableSeats(seats);
        
        return routeRepository.save(route);
    }
    
    @Override
    public void removeRoute(Long routeId, Long driverId) {
        Route route = routeRepository.findById(routeId)
            .orElseThrow(() -> new RuntimeException("Route not found"));
        
        if (!route.getDriver().getId().equals(driverId)) {
            throw new UnauthorizedAccessException("Only the route creator can remove it");
        }
        
        routeRepository.delete(route);
    }
    
    @Override
    public List<Route> searchRoutes(String source, String destination, LocalDateTime departureTime) {
        return routeRepository.findBySourceContainingAndDestinationContainingAndDepartureTimeAfter(
            source, destination, departureTime);
    }
    
    @Override
    public List<Route> getDriverRoutes(Long driverId) {
        return routeRepository.findByDriverId(driverId);
    }
    @Override
    public Route updateRoute(Long routeId, Long driverId, String source, String destination,
                            LocalDateTime departureTime, int seats) {
        Route route = routeRepository.findById(routeId)
            .orElseThrow(() -> new RuntimeException("Route not found"));
        
        if (!route.getDriver().getId().equals(driverId)) {
            throw new UnauthorizedAccessException("Only the route creator can update it");
        }
        
        route.setSource(source);
        route.setDestination(destination);
        route.setDepartureTime(departureTime);
        route.setAvailableSeats(seats);
        
        return routeRepository.save(route);
    }
    
    @Override
    public void markRouteAsCompleted(Long routeId, Long driverId) {
        Route route = routeRepository.findById(routeId)
            .orElseThrow(() -> new RuntimeException("Route not found"));
        
        if (!route.getDriver().getId().equals(driverId)) {
            throw new UnauthorizedAccessException("Only the route creator can mark it as completed");
        }
        
        route.setCompleted(true);
        routeRepository.save(route);
    }

    @Override
    public List<Route> getDriverRoutes(Long driverId, boolean completed) {
        // Return empty list instead of null
        return routeRepository.findByDriverIdAndCompleted(driverId, completed);
    }
}