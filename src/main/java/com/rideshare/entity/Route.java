package com.rideshare.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "routes")
public class Route {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	    
	    private String source;
	    private String destination;
	    
	    @Column(name = "departure_time")
	    private LocalDateTime departureTime;
	    
	    @Column(name = "available_seats")
	    private int availableSeats;
	    
	    private boolean completed;
    
    public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSource() {
		return source;
	}

	public void setSource(String source) {
		this.source = source;
	}

	public String getDestination() {
		return destination;
	}

	public void setDestination(String destination) {
		this.destination = destination;
	}

	public LocalDateTime getDepartureTime() {
		return departureTime;
	}

	public void setDepartureTime(LocalDateTime departureTime) {
		this.departureTime = departureTime;
	}

	public int getAvailableSeats() {
		return availableSeats;
	}

	public void setAvailableSeats(int availableSeats) {
		this.availableSeats = availableSeats;
	}

	public User getDriver() {
		return driver;
	}

	public void setDriver(User driver) {
		this.driver = driver;
	}

	
    
    @ManyToOne
    @JoinColumn(name = "driver_id")
    private User driver;



	public void setCompleted(boolean b) {
		// TODO Auto-generated method stub
		this.completed=b; 
		
	}
    
}