package com.rideshare.service;

import com.rideshare.entity.Route;
import com.rideshare.entity.User;
import java.time.LocalDateTime;
import java.util.List;

public interface RouteService {
    Route addRoute(User driver, String source, String destination, LocalDateTime departureTime, int seats);
    void removeRoute(Long routeId, Long driverId);
    List<Route> searchRoutes(String source, String destination, LocalDateTime departureTime);
    List<Route> getDriverRoutes(Long driverId);
    Route updateRoute(Long routeId, Long driverId, String source, String destination, 
            LocalDateTime departureTime, int seats);

void markRouteAsCompleted(Long routeId, Long driverId);
List<Route> getDriverRoutes(Long id, boolean b);
}