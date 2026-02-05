package com.example.TruckBookingApp.model;

import java.time.LocalDateTime;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "trips")
public class Trip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "load_request_id", nullable = false)
    private LoadRequest loadRequest;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id")
    @JsonIgnore  // Add this line
    private Driver driver;

    @Column(unique = true, nullable = false)
    private String tripId;
    
    private boolean prebooked;

    @Column(name = "status", nullable = false)
    private String status; // only one field mapped to DB column

    @Column
    private String route;

    @Column
    private Double distance;

    @Column
    private Double fareAmount;

    @Column
    private LocalDateTime startTime;

    @Column
    private LocalDateTime endTime;

    @Column
    private LocalDateTime pickupTime;

    @Column
    private LocalDateTime deliveryTime;

    // Constructor
    public Trip() {
    	this.tripId = UUID.randomUUID().toString();
    	}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTripId() { return tripId; }
    public void setTripId(String tripId) { this.tripId = tripId; }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }


    public LoadRequest getLoadRequest() { return loadRequest; }
    public void setLoadRequest(LoadRequest loadRequest) { this.loadRequest = loadRequest; }

    public boolean isPrebooked() { return prebooked; }
    public void setPrebooked(boolean prebooked) { this.prebooked = prebooked; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRoute() { return route; }
    public void setRoute(String route) { this.route = route; }

    public Double getDistance() { return distance; }
    public void setDistance(Double distance) { this.distance = distance; }

    public Double getFareAmount() { return fareAmount; }
    public void setFareAmount(Double fareAmount) { this.fareAmount = fareAmount; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public LocalDateTime getPickupTime() { return pickupTime; }
    public void setPickupTime(LocalDateTime pickupTime) { this.pickupTime = pickupTime; }

    public LocalDateTime getDeliveryTime() { return deliveryTime; }
    public void setDeliveryTime(LocalDateTime deliveryTime) { this.deliveryTime = deliveryTime; }

	public void setTripStatus(String status2) {
		// TODO Auto-generated method stub
		
	}

	public void setPickupLocation(String pickupLocation) {
		// TODO Auto-generated method stub
		
	}

	public void setDropLocation(String dropLocation) {
		// TODO Auto-generated method stub
		
	}

	public void setScheduledTime(LocalDateTime scheduledTime) {
		// TODO Auto-generated method stub
		
	}

	public Object getTripStatus() {
		// TODO Auto-generated method stub
		return null;
	}

	public void setPayment(Payment payment) {
		// TODO Auto-generated method stub
		
	}

	public Object getPayment() {
		// TODO Auto-generated method stub
		return null;
	}
}