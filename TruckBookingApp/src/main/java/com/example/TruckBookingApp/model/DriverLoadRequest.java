package com.example.TruckBookingApp.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "driver_load_requests")
public class DriverLoadRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ================= DRIVER DETAILS =================
//    @Column(name = "driver_id")
//    private Long driverId;

    @Column(name = "driver_name")
    private String driverName;

    @Column(name = "phone_number")
    private String phoneNumber;

    // ================= VEHICLE DETAILS =================
    @Column(name = "truck_number")
    private String truckNumber;

    @Column(name = "truck_capacity")
    private Double truckCapacity;

    @Column(name = "truck_type")
    private String truckType;

    // ================= DATE & TIME =================
    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id", nullable = false)
    @JsonIgnore 
    private Driver driver;

    // ================= LOCATION DETAILS =================
    @Column(name = "start_location")
    private String startLocation;

    @Column(name = "end_location")
    private String endLocation;

    @Column(name = "current_location")
    private String currentLocation;

    @Column(name = "destination_location")
    private String destinationLocation;

    // ================= LOAD DETAILS =================
    @Column(name = "load_type")
    private String loadType;

    private Double weight;

    @Column(name = "need_load")
    private String needLoad;

    private String message;
    
    @Column(name = "immediate_trip")
    private Boolean immediateTrip;

    // ================= BIDDING / TRIP =================
    @Column(name = "bid_amount")
    private Double bidAmount;

    @Column(name = "trip_id")
    private Long tripId;

    @Column(name = "proposed_delivery_time")
    private LocalDateTime proposedDeliveryTime;

    // ================= STATUS & AUDIT =================
    private String status;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "truck_image_path")
    private String truckImagePath;

    // ================= AUTO TIMESTAMPS =================
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) this.status = "PENDING";
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // ================= GETTERS & SETTERS =================

    public Long getId() { return id; }

//    public Long getDriverId() { return driverId; }
//    public void setDriverId(Long driverId) { this.driverId = driverId; }

    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getTruckNumber() { return truckNumber; }
    public void setTruckNumber(String truckNumber) { this.truckNumber = truckNumber; }

    public Double getTruckCapacity() { return truckCapacity; }
    public void setTruckCapacity(Double truckCapacity) { this.truckCapacity = truckCapacity; }

    public String getTruckType() { return truckType; }
    public void setTruckType(String truckType) { this.truckType = truckType; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public String getStartLocation() { return startLocation; }
    public void setStartLocation(String startLocation) { this.startLocation = startLocation; }

    public String getEndLocation() { return endLocation; }
    public void setEndLocation(String endLocation) { this.endLocation = endLocation; }

    public String getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(String currentLocation) { this.currentLocation = currentLocation; }

    public String getDestinationLocation() { return destinationLocation; }
    public void setDestinationLocation(String destinationLocation) { this.destinationLocation = destinationLocation; }

    public String getLoadType() { return loadType; }
    public void setLoadType(String loadType) { this.loadType = loadType; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public Double getBidAmount() { return bidAmount; }
    public void setBidAmount(Double bidAmount) { this.bidAmount = bidAmount; }

    public String getNeedLoad() { return needLoad; }
    public void setNeedLoad(String needLoad) { this.needLoad = needLoad; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Long getTripId() { return tripId; }
    public void setTripId(Long tripId) { this.tripId = tripId; }

    public LocalDateTime getProposedDeliveryTime() { return proposedDeliveryTime; }
    public void setProposedDeliveryTime(LocalDateTime proposedDeliveryTime) { this.proposedDeliveryTime = proposedDeliveryTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public String getTruckImagePath() { return truckImagePath; }
    public void setTruckImagePath(String truckImagePath) { this.truckImagePath = truckImagePath; }
    
    public void setImmediateTrip(Boolean immediateTrip) {
        this.immediateTrip = immediateTrip;
    }

	public void setDriver(Driver driver) {
	    this.driver = driver;
	}


	public Long getDriverId() {
	    return driver != null ? driver.getId() : null;
	}

	public Driver getDriver() {
	    return driver;
	}


}
