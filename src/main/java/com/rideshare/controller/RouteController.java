package com.rideshare.controller;

import com.rideshare.entity.Route;
import com.rideshare.entity.User;
import com.rideshare.service.RouteService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/routes")
public class RouteController {
    private final RouteService routeService;
    
    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }
    
    @GetMapping("/my-routes")
    public String getMyRoutes(@AuthenticationPrincipal User user, Model model) {
        List<Route> routes = routeService.getDriverRoutes(user.getId());
        model.addAttribute("routes", routes);
        return "routes/my-routes";
    }
    
    @GetMapping("/search")
    public String searchRoutes(
        @RequestParam(required = false) String source,
        @RequestParam(required = false) String destination,
        @RequestParam(required = false) String departureTime,
        Model model) {
        
        LocalDateTime time = departureTime != null ? LocalDateTime.parse(departureTime) : LocalDateTime.now();
        List<Route> routes = routeService.searchRoutes(source, destination, time);
        model.addAttribute("routes", routes);
        return "routes/search-results";
    }
    
    @PostMapping("/add")
    public String addRoute(
        @AuthenticationPrincipal User user,
        @RequestParam String source,
        @RequestParam String destination,
        @RequestParam String departureTime,
        @RequestParam int seats) {
        
        routeService.addRoute(user, source, destination, LocalDateTime.parse(departureTime), seats);
        return "redirect:/routes/my-routes";
    }
    
    @PostMapping("/{id}/delete")
    public String deleteRoute(@AuthenticationPrincipal User user, @PathVariable Long id) {
        routeService.removeRoute(id, user.getId());
        return "redirect:/routes/my-routes";
    }
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal User user, Model model) {
        List<Route> routes = routeService.getDriverRoutes(user.getId());
        model.addAttribute("routes", routes);
        model.addAttribute("user", user);
        return "dashboard";
    }
    
    @PostMapping("/{id}/update")
    public String updateRoute(
        @AuthenticationPrincipal User user,
        @PathVariable Long id,
        @RequestParam String source,
        @RequestParam String destination,
        @RequestParam String departureTime,
        @RequestParam int seats) {
        
        routeService.updateRoute(id, user.getId(), source, destination, 
                               LocalDateTime.parse(departureTime), seats);
        return "redirect:/dashboard?section=my-routes";
    }
    
    @PostMapping("/{id}/complete")
    public String markRouteAsCompleted(
        @AuthenticationPrincipal User user,
        @PathVariable Long id) {
        
        routeService.markRouteAsCompleted(id, user.getId());
        return "redirect:/dashboard?section=my-routes";
    }
    
    
}