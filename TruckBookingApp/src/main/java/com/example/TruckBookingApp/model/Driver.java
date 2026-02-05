package com.example.TruckBookingApp.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.annotation.JsonProperty;

@Entity
@Table(name = "drivers")
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonProperty("driverId")
    private Long id;

    // Personal Details
    @Column(nullable = false)
    private String fullName;

    @OneToMany(mappedBy = "driver")
    private List<DriverLoadRequest> loadRequests;


    @Column(nullable = false, unique = true)
    private String phoneNumber;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true)
    private String licenseNumber;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String address;

    // Truck Details
    @Column(nullable = false, unique = true)
    private String truckNumber;

    @Column(nullable = false)
    private String truckType;

    @Column(nullable = false)
    private String truckCapacity;

    @Column(nullable = false)
    private String truckMake;

    @Column(nullable = false)
    private String truckModel;

    @Column(nullable = false)
    private String truckYear;

    @Column(nullable = false)
    private String truckColor;

    @Column(nullable = false)
    private String fuelType;

    @Column(nullable = false)
    private String rcNumber;

    @Column(nullable = false)
    private String insuranceNumber;

//    // File Paths
    @Column(nullable = true)
    private String driverPhotoPath;

    @Column(nullable = true)
    private String licenseImagePath;

    @Column(nullable = true)
    private String truckImagePath;

    @Column(nullable = true)
    private String rcBookPath;

    @Column(nullable = true)
    private String insurancePath;

    // Status
    @Column(nullable = false)
    private String status = "PENDING";

    @Column(nullable = false)
    private LocalDateTime registeredAt = LocalDateTime.now();

    @Column(nullable = true)
    private LocalDateTime approvedAt;

    @Column(nullable = true)
    private String approvedBy;

    @Column(nullable = false)
    private Double rating = 0.0;

    @Column(nullable = false)
    private Integer totalTrips = 0;

    @Column(nullable = false)
    private Integer completedTrips = 0;

    @Column(nullable = false)
    private Double totalEarnings = 0.0;

    // Current Location
    private Double currentLatitude;
    private Double currentLongitude;
    private String currentLocation;

    // Constructors
    public Driver() {}

    // Getters and Setters (only the important ones shown for brevity)
//     public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getTruckNumber() { return truckNumber; }
    public void setTruckNumber(String truckNumber) { this.truckNumber = truckNumber; }
    
    public String getTruckType() { return truckType; }
    public void setTruckType(String truckType) { this.truckType = truckType; }
    
    public String getTruckCapacity() { return truckCapacity; }
    public void setTruckCapacity(String truckCapacity) { this.truckCapacity = truckCapacity; }
    
    public String getTruckMake() { return truckMake; }
    public void setTruckMake(String truckMake) { this.truckMake = truckMake; }
    
    public String getTruckModel() { return truckModel; }
    public void setTruckModel(String truckModel) { this.truckModel = truckModel; }
    
    public String getTruckYear() { return truckYear; }
    public void setTruckYear(String truckYear2) { this.truckYear = truckYear2; }
    
    public String getTruckColor() { return truckColor; }
    public void setTruckColor(String truckColor) { this.truckColor = truckColor; }
    
    public String getFuelType() { return fuelType; }
    public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    
    public String getRcNumber() { return rcNumber; }
    public void setRcNumber(String rcNumber) { this.rcNumber = rcNumber; }
    
    public String getInsuranceNumber() { return insuranceNumber; }
    public void setInsuranceNumber(String insuranceNumber) { this.insuranceNumber = insuranceNumber; }
//    
    public String getDriverPhotoPath() { return driverPhotoPath; }
    public void setDriverPhotoPath(String driverPhotoPath) { this.driverPhotoPath = driverPhotoPath; }
    
    public String getLicenseImagePath() { return licenseImagePath; }
    public void setLicenseImagePath(String licenseImagePath) { this.licenseImagePath = licenseImagePath; }
    
    public String getTruckImagePath() { return truckImagePath; }
    public void setTruckImagePath(String truckImagePath) { this.truckImagePath = truckImagePath; }
    
    public String getRcBookPath() { return rcBookPath; }
    public void setRcBookPath(String rcBookPath) { this.rcBookPath = rcBookPath; }
    
    public String getInsurancePath() { return insurancePath; }
    public void setInsurancePath(String insurancePath) { this.insurancePath = insurancePath; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
    
    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }
    
    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    
    public Double getRating() { return rating; }
    public void setRating(Double rating) { this.rating = rating; }
    
    public Integer getTotalTrips() { return totalTrips; }
    public void setTotalTrips(Integer totalTrips) { this.totalTrips = totalTrips; }
    
    public Integer getCompletedTrips() { return completedTrips; }
    public void setCompletedTrips(Integer completedTrips) { this.completedTrips = completedTrips; }
    
    public Double getTotalEarnings() { return totalEarnings; }
    public void setTotalEarnings(Double totalEarnings) { this.totalEarnings = totalEarnings; }
    
    public Double getCurrentLatitude() { return currentLatitude; }
    public void setCurrentLatitude(Double currentLatitude) { this.currentLatitude = currentLatitude; }
    
    public Double getCurrentLongitude() { return currentLongitude; }
    public void setCurrentLongitude(Double currentLongitude) { this.currentLongitude = currentLongitude; }
    
    public String getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(String currentLocation) { this.currentLocation = currentLocation; }

    public Long getId() {
        return id;
    }

	public void updateAvailability(String currentLocation2, String destinationLocation, LocalDate availableFromDate,
			LocalTime availableFromTime, LocalTime availableToTime, String needLoad) {
		// TODO Auto-generated method stub
		
	}

	public MultipartFile getDriverId() {
		// TODO Auto-generated method stub
		return null;
	}

	public void setDriverId(String driverId) {
		// TODO Auto-generated method stub
		
	}

	public void markAsBusy() {
		// TODO Auto-generated method stub
		
	}

	public void markAsAvailable() {
		// TODO Auto-generated method stub
		
	}

	public void setNeedLoad(String needLoad) {
		// TODO Auto-generated method stub
		
	}

	public void setUpdatedAt(LocalDateTime now) {
		// TODO Auto-generated method stub
		
	}


}
