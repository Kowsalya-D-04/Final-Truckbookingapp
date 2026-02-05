//package com.example.TruckBookingApp.service;
//
//import java.io.File;
//import java.io.IOException;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.nio.file.StandardCopyOption;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.LocalTime;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//
//import com.example.TruckBookingApp.model.Driver;
//import com.example.TruckBookingApp.model.DriverLoadRequest;
//import com.example.TruckBookingApp.model.LoadRequest;
//import com.example.TruckBookingApp.model.Trip;
//import com.example.TruckBookingApp.repository.DriverLoadRequestRepository;
//import com.example.TruckBookingApp.repository.DriverRepository;
//import com.example.TruckBookingApp.repository.LoadRequestRepository;
//import com.example.TruckBookingApp.repository.TripRepository;
//
//import io.micrometer.common.lang.Nullable;
//import jakarta.transaction.Transactional;
//
//@Service
//@Transactional
//public class DriverService {
//
//    private final DriverRepository driverRepository;
//    private final TripRepository tripRepository;
//    private final LoadRequestRepository loadRequestRepository;
//    private final DriverLoadRequestRepository driverLoadRequestRepository;
//
//    @Autowired
//    public DriverService(
//            DriverRepository driverRepository,
//            TripRepository tripRepository,
//            LoadRequestRepository loadRequestRepository,
//            DriverLoadRequestRepository driverLoadRequestRepository
//    ) {
//        this.driverRepository = driverRepository;
//        this.tripRepository = tripRepository;
//        this.loadRequestRepository = loadRequestRepository;
//        this.driverLoadRequestRepository = driverLoadRequestRepository;
//    }
//
//
//
////	    // ================== CONFIG ==================
//	private final String uploadDir = "C:/TruckAppUploads/";
//	private final String fileBaseUrl = "http://localhost:8080/files/";
//	private final String defaultImageUrl = "http://localhost:8080/images/";
//	private Object loadRequestRepository1;
//
//	// ================== SAVE FILE (ONLY FILENAME) ==================
//	private String saveFile(MultipartFile file) throws IOException {
//	    if (file == null || file.isEmpty()) return null;
//
//	    File dir = new File(uploadDir);
//	    if (!dir.exists()) dir.mkdirs();
//
//	    String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
//	    File destination = new File(dir, fileName);
//	    file.transferTo(destination);
//
//	    return fileName; // ✅ only filename saved in DB
//	}
//
//	// ================== BUILD FILE URL ==================
//	public String buildFileUrl(String fileName, String defaultFile) {
//	    if (fileName == null || fileName.isBlank()) {
//	        return defaultImageUrl + defaultFile; // fallback default
//	    }
//
//	    // Remove any old absolute paths (C:/ or /)
//	    if (fileName.contains("/") || fileName.contains("\\")) {
//	        fileName = fileName.substring(fileName.lastIndexOf("/") + 1);
//	    }
//
//	    return fileBaseUrl + fileName;
//	}
//
//	// ================== REGISTER DRIVER ==================
//	public Driver registerDriver(
//	        String fullName, String phoneNumber, String email, String password,
//	        String licenseNumber, String rcNumber, String insuranceNumber,
//	        String truckNumber, String truckType, String truckMake, String truckModel,
//	        String truckYear, String truckColor, String truckCapacity, String fuelType,
//	        String address,
//	        MultipartFile driverPhoto, MultipartFile licenseImage,
//	        MultipartFile rcBook, MultipartFile insuranceDoc, MultipartFile truckImage
//	) throws IOException {
//
//	    // ================== VALIDATIONS ==================
//	    if (driverRepository.existsByPhoneNumber(phoneNumber))
//	        throw new RuntimeException("Phone number already exists");
//	    if (driverRepository.existsByEmail(email))
//	        throw new RuntimeException("Email already exists");
//	    if (driverRepository.existsByLicenseNumber(licenseNumber))
//	        throw new RuntimeException("License already exists");
//	    if (driverRepository.existsByTruckNumber(truckNumber))
//	        throw new RuntimeException("Truck already exists");
//
//	    Driver driver = new Driver();
//
//	    // ================== BASIC INFO ==================
//	    driver.setFullName(fullName);
//	    driver.setPhoneNumber(phoneNumber);
//	    driver.setEmail(email);
//	    driver.setPassword(password);
//	    driver.setAddress(address);
//	    driver.setRegisteredAt(LocalDateTime.now());
//
//	    // ================== DOCUMENTS ==================
//	    driver.setLicenseNumber(licenseNumber);
//	    driver.setRcNumber(rcNumber);
//	    driver.setInsuranceNumber(insuranceNumber);
//
//	    // ================== TRUCK INFO ==================
//	    driver.setTruckNumber(truckNumber);
//	    driver.setTruckType(truckType);
//	    driver.setTruckMake(truckMake);
//	    driver.setTruckModel(truckModel);
//	    driver.setTruckYear(truckYear);
//	    driver.setTruckColor(truckColor);
//	    driver.setTruckCapacity(truckCapacity);
//	    driver.setFuelType(fuelType);
//
//	    // ================== FILES ==================
//	    driver.setDriverPhotoPath(saveFile(driverPhoto));
//	    driver.setLicenseImagePath(saveFile(licenseImage));
//	    driver.setRcBookPath(saveFile(rcBook));
//	    driver.setInsurancePath(saveFile(insuranceDoc));
//	    driver.setTruckImagePath(saveFile(truckImage));
//
//	    // ================== DEFAULTS ==================
//	    driver.setStatus("PENDING");
//	    driver.setRating(0.0);
//	    driver.setTotalTrips(0);
//	    driver.setCompletedTrips(0);
//	    driver.setTotalEarnings(0.0);
//
//	    return driverRepository.save(driver);
//	}
//
//
////login
//        public Driver login(String phoneNumber, String password) {
//
//            Driver driver = driverRepository.findByPhoneNumber(phoneNumber)
//                    .orElse(null);
//
//            if (driver == null) {
//                throw new RuntimeException("Driver not found");
//            }
//
//            if (!driver.getPassword().equals(password)) {
//                throw new RuntimeException("Invalid password");
//            }
//
//            return driver;
//        }
//      
//    
//
//   
////  
//   //get assigned trip     
//     // ✅ Constructor Injection (MANDATORY)
//        public DriverService(TripRepository tripRepository) {
//            this.tripRepository = tripRepository;
//			this.driverLoadRequestRepository = null;
//		    this.loadRequestRepository = null;
//		
//			
//        }
//
//        public Map<String, Object> getAssignedTrips(Long driverId) {
//            Map<String, Object> response = new HashMap<>();
//
//            List<Trip> trips = tripRepository.findByDriver_Id(driverId);
//            List<Map<String, Object>> tripList = new ArrayList<>();
//
//            for (Trip trip : trips) {
//                if (trip.getLoadRequest() != null) {
//                    Map<String, Object> tripMap = new HashMap<>();
//                    tripMap.put("tripId", trip.getTripId());
//                    tripMap.put("tripEntityId", trip.getId());
//                    tripMap.put("pickup", trip.getLoadRequest().getPickupLocation());
//                    tripMap.put("drop", trip.getLoadRequest().getDropLocation());
//                    tripMap.put("loadType", trip.getLoadRequest().getLoadType());
//                    tripMap.put("weight", trip.getLoadRequest().getWeight());
//                    tripMap.put("status", trip.getTripStatus());
//
//                    if (trip.getLoadRequest().getCustomer() != null) {
//                        tripMap.put("customerName",
//                                trip.getLoadRequest().getCustomer().getName());
//                    }
//
//                    tripList.add(tripMap);
//                }
//            }
//
//            response.put("success", true);
//            response.put("trips", tripList);
//            return response;
//        }
//     
////    
////
//// //prebookedtrip          
////         
////
////            @Autowired
////            public DriverService(TripRepository tripRepository, DriverRepository driverRepository, LoadRequestRepository loadRequestRepository) {
////                this.tripRepository = tripRepository;
////                this.driverRepository = driverRepository;
////                this.loadRequestRepository1 = loadRequestRepository;
////				this.driverLoadRequestRepository = null;
////				this.loadRequestRepository = null;
////            }
//
//
//
////                // Create a prebooked trip
////                public Map<String, Object> prebookTrip(Long driverId, Map<String, Object> requestBody) {
////                    Map<String, Object> response = new HashMap<>();
////
////                    // 1️⃣ Get driver
////                    Driver driver = driverRepository.findById(driverId)
////                            .orElseThrow(() -> new IllegalArgumentException("Driver not found with id: " + driverId));
////
////                    // 2️⃣ Get load request
////                    Long loadRequestId = Long.valueOf(requestBody.get("loadRequestId").toString());
////                    LoadRequest loadRequest = loadRequestRepository1.findById(loadRequestId.toString())
////                            .orElseThrow(() -> new IllegalArgumentException("LoadRequest not found with id: " + loadRequestId));
////
////                    // 3️⃣ Scheduled time
////                    LocalDateTime scheduledTime = LocalDateTime.parse(requestBody.get("scheduledTime").toString());
////
////                    // 4️⃣ Pickup & Drop
////                    String pickupLocation = (String) requestBody.get("pickupLocation");
////                    String dropLocation = (String) requestBody.get("dropLocation");
////
////                    if (pickupLocation == null || dropLocation == null) {
////                        throw new IllegalArgumentException("pickupLocation and dropLocation are required");
////                    }
////
////                    // 5️⃣ Create trip
////                    Trip trip = new Trip();
////                    trip.setDriver(driver);
////                    trip.setLoadRequest(loadRequest);
////                    trip.setStatus("PREBOOKED");   // ✅ Use status to track prebooked trips
////                    trip.setPickupLocation(pickupLocation);
////                    trip.setDropLocation(dropLocation);
////                    trip.setScheduledTime(scheduledTime);
////
////                    // Optional fields
////                    if (requestBody.get("fareAmount") != null) {
////                        trip.setFareAmount(Double.valueOf(requestBody.get("fareAmount").toString()));
////                    }
////                    if (requestBody.get("route") != null) {
////                        trip.setRoute((String) requestBody.get("route"));
////                    }
////
////                    // 6️⃣ Save trip
////                    tripRepository.save(trip);
////
////                    // 7️⃣ Response
////                    response.put("success", true);
////                    response.put("message", "Trip prebooked successfully");
////                    response.put("tripId", trip.getId());
////
////                    return response;
////                }
////
////                // Get all prebooked trips for a driver
////                public List<Trip> getPrebookedTrips1(Long driverId) {
////                    Driver driver = driverRepository.findById(driverId)
////                            .orElseThrow(() -> new IllegalArgumentException("Driver not found with id: " + driverId));
////
////                    return tripRepository.findByDriverAndStatus(driver, "PREBOOKED");
////                }
////            
//        
//        
//        
//   // Update Trip Status
//        public Map<String, Object> updateTripStatus(String tripId, String status) {
//            Map<String, Object> response = new HashMap<>();
//
//            // Find trip by tripId
//            Trip trip = tripRepository.findByTripId(tripId).orElse(null);
//            if (trip == null) {
//                response.put("success", false);
//                response.put("message", "Trip not found");
//                return response;
//            }
//
//            // Update status
//            trip.setTripStatus(status);
//            tripRepository.save(trip);
//
//            response.put("success", true);
//            response.put("message", "Trip status updated successfully");
//            response.put("tripId", trip.getTripId());
//            response.put("status", trip.getTripStatus());
//
//            return response;
//        }
//    
//    
//    // Update Driver Location
//    public Map<String, Object> updateLocation(Long driverId, Double lat, Double lng, String location) {
//        Map<String, Object> response = new HashMap<>();
//        
//        Driver driver = driverRepository.findById(driverId).orElse(null);
//        if (driver == null) {
//            return errorResponse("Driver not found");
//        }
//        
//        driver.setCurrentLatitude(lat);
//        driver.setCurrentLongitude(lng);
//        driver.setCurrentLocation(location);
//        driverRepository.save(driver);
//        
//        response.put("success", true);
//        response.put("message", "Location updated");
//        
//        return response;
//    }
//
//    //get driver profile
//    public Map<String, Object> getDriverProfile(Long driverId) {
//        Map<String, Object> response = new HashMap<>();
//
//        Driver driver = driverRepository.findById(driverId).orElse(null);
//        if (driver == null) {
//            return errorResponse("Driver not found");
//        }
//
//        Map<String, Object> profile = new HashMap<>();
//
//        // 🔹 BASIC DETAILS
//        profile.put("driverId", driver.getId());
//        profile.put("fullName", driver.getFullName());
//        profile.put("phoneNumber", driver.getPhoneNumber());
//        profile.put("email", driver.getEmail());
//        profile.put("address", driver.getAddress());
//        profile.put("status", driver.getStatus());
//
//        // 🔹 LICENSE & DOCUMENT DETAILS
//        profile.put("licenseNumber", driver.getLicenseNumber());
//        profile.put("rcNumber", driver.getRcNumber());
//        profile.put("insuranceNumber", driver.getInsuranceNumber());
//
//        // 🔹 TRUCK DETAILS (16 TEXT FIELDS ✔️)
//        profile.put("truckNumber", driver.getTruckNumber());
//        profile.put("truckType", driver.getTruckType());
//        profile.put("truckCapacity", driver.getTruckCapacity());
//        profile.put("truckMake", driver.getTruckMake());
//        profile.put("truckModel", driver.getTruckModel());
//        profile.put("truckYear", driver.getTruckYear());
//        profile.put("truckColor", driver.getTruckColor());
//        profile.put("fuelType", driver.getFuelType());
//
//        // 🔹 DRIVER STATS
//        profile.put("rating", driver.getRating());
//        profile.put("totalTrips", driver.getTotalTrips());
//        profile.put("completedTrips", driver.getCompletedTrips());
//        profile.put("totalEarnings", driver.getTotalEarnings());
//
//        
//        // 🔥 FILE PATHS (5 FILES ✔️)
//        profile.put("driverPhotoPath", driver.getDriverPhotoPath());
//        profile.put("licenseImagePath", driver.getLicenseImagePath());
//        profile.put("rcBookPath", driver.getRcBookPath());
//        profile.put("insurancePath", driver.getInsurancePath());
//        profile.put("truckImagePath", driver.getTruckImagePath());
//
//        response.put("success", true);
//        response.put("profile", profile);
//
//        return response;
//    }
//
//
//	private Map<String, Object> errorResponse(String string) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	public @Nullable Object registerDriver(Driver driver, MultipartFile truckImage) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	public Map<String, Object> registerDriver(String fullName, String phoneNumber, String password, String licenseNumber,
//			String email, String address, MultipartFile[] files) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//
//	public @Nullable Object registerDriver1(String fullName, String phoneNumber, String password, String licenseNumber,
//			String email, String address, String truckNumber, String truckType, String truckCapacity, String truckMake,
//			String truckModel, String truckYear, String truckColor, String fuelType, String rcNumber,
//			String insuranceNumber, MultipartFile[] attachment) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	public @Nullable Object registerDriver1(String fullName, String phoneNumber, String password, String licenseNumber,
//			String email, String address, String truckNumber, String truckType, String truckCapacity, String truckMake,
//			String truckModel, Integer truckYear, String truckColor, String fuelType, String rcNumber,
//			String insuranceNumber, MultipartFile driverPhoto, MultipartFile rcImage, MultipartFile truckImage,
//			MultipartFile licenseImage, MultipartFile insuranceImage) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	public Map<String, Object> registerDriverSimple(String fullName, String phoneNumber, String password,
//			String licenseNumber, String email, String address, String truckNumber, String truckType,
//			String truckCapacity, String truckMake, String truckModel, Integer truckYear, String truckColor,
//			String fuelType, String rcNumber, String insuranceNumber) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//
//
//
//
//
//
//	public Map<String, Object> registerDriver1(String fullName, String phoneNumber, String password,
//			String licenseNumber, String email, String address, String truckNumber, String truckType,
//			String truckCapacity, String truckMake, String truckModel, Integer truckYear, String truckColor,
//			String fuelType, String rcNumber, String insuranceNumber, MultipartFile[] files) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	public Driver findById(Long id) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	public Driver findByPhoneNumber(String phone) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	public Map<String, Object> prebookTrip(String tripId, Long driverId, Long loadRequestId, LocalDateTime startTime,
//			Double fareAmount, String route) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	public List<Trip> getPrebookedTrips(Long driverId) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	public List<DriverLoadRequest> getLoadRequestsByDriver(Long driverId) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//	public DriverLoadRequest createLoadRequest(DriverLoadRequest request) {
//		// TODO Auto-generated method stub
//		return null;
//	}
//
//
//
////
////    
////    // Register new driver
////    public Driver registerDriver(Driver driver) {
////        // Check if phone number already exists
////        Optional<Driver> existingDriver = driverRepository.findByPhoneNumber(driver.getPhoneNumber());
////        if (existingDriver.isPresent()) {
////            throw new RuntimeException("Driver with this phone number already exists");
////        }
////        
////        // Generate driver ID if not provided
////        if (driver.getDriverId() == null || driver.getDriverId().isEmpty()) {
////            driver.setDriverId(generateDriverId());
////        }
////        
////        return driverRepository.save(driver);
////    }
////    
////    // Get all drivers
////    public List<Driver> getAllDrivers() {
////        return driverRepository.findAll();
////    }
////    
////    // Get driver by ID
////    public Driver getDriverById(Long id) {
////        return driverRepository.findById(id)
////                .orElseThrow(() -> new RuntimeException("Driver not found with id: " + id));
////    }
////    
////    // Get driver by phone number
////    public Driver getDriverByPhone(String phoneNumber) {
////        return driverRepository.findByPhoneNumber(phoneNumber)
////                .orElseThrow(() -> new RuntimeException("Driver not found with phone: " + phoneNumber));
////    }
////    
////    // Update driver availability
////    public Driver updateDriverAvailability(Long driverId, String currentLocation, 
////                                          String destinationLocation, LocalDate availableFromDate, 
////                                          LocalTime availableFromTime, LocalTime availableToTime, 
////                                          String needLoad) {
////        Driver driver = getDriverById(driverId);
////        driver.updateAvailability(currentLocation, destinationLocation, 
////                                 availableFromDate, availableFromTime, 
////                                 availableToTime, needLoad);
////        return driverRepository.save(driver);
////    }
////    
////    // Find available drivers who need load
////    public List<Driver> getAvailableDrivers() {
////        return driverRepository.findByStatusAndNeedLoad("AVAILABLE", "YES");
////    }
////    
////    // Find drivers by location
////    public List<Driver> getDriversByLocation(String location) {
////        return driverRepository.findByCurrentLocationContainingIgnoreCase(location);
////    }
////    
////    // Find drivers matching route
////    public List<Driver> getDriversMatchingRoute(String fromLocation, String toLocation) {
////        return driverRepository.findDriversMatchingRoute(fromLocation, toLocation);
////    }
////    
////    // Mark driver as busy
////    public Driver markDriverAsBusy(Long driverId) {
////        Driver driver = getDriverById(driverId);
////        driver.markAsBusy();
////        return driverRepository.save(driver);
////    }
////    
////    // Mark driver as available
////    public Driver markDriverAsAvailable(Long driverId) {
////        Driver driver = getDriverById(driverId);
////        driver.markAsAvailable();
////        return driverRepository.save(driver);
////    }
////    
////    // Update load preference
////    public Driver updateLoadPreference(Long driverId, String needLoad) {
////        Driver driver = getDriverById(driverId);
////        driver.setNeedLoad(needLoad);
////        return driverRepository.save(driver);
////    }
////    
////    // Delete driver
////    public void deleteDriver(Long driverId) {
////        Driver driver = getDriverById(driverId);
////        driverRepository.delete(driver);
////    }
////    
////    // Helper: Generate driver ID
////    private String generateDriverId() {
////        long count = driverRepository.count();
////        return "DR" + String.format("%03d", count + 1);
////    }
////}
//	
//	//createloadrequest
//	
// public Map<String, Object> createDriverLoadRequest(
//	            Long driverId,
//	            String truckType,
//	            Double truckCapacity,
//	            String truckNumber,
//	            String pickupLocation,
//	            String dropLocation,
//	            String loadType,
//	            Double weight,
//	            LocalDate availableDate,
//	            LocalTime availableTime,
//	            Boolean immediateTrip,
//	            String message,
//	            MultipartFile loadImage
//	    ) {
//	        Map<String, Object> response = new HashMap<>();
//	        try {
//	            Driver driver = driverRepository.findById(driverId).orElse(null);
//	            if (driver == null) {
//	                response.put("success", false);
//	                response.put("message", "Driver not found");
//	                return response;
//	            }
//
//	            DriverLoadRequest request = new DriverLoadRequest();
//	            request.setDriver(driver);
//	            request.setDriverName(driver.getFullName());
//	            request.setPhoneNumber(driver.getPhoneNumber());
//	            request.setTruckType(truckType);
//	            request.setTruckCapacity(truckCapacity);
//	            request.setTruckNumber(truckNumber);
//	            request.setPickupLocation(pickupLocation);
//	            request.setDropLocation(dropLocation);
//	            request.setLoadType(loadType);
//	            request.setWeight(weight);
//	            request.setAvailableFromDate(availableDate);
//	            request.setAvailableFromTime(availableTime);
//	            request.setImmediateTrip(immediateTrip);
//	            request.setMessage(message);
//
//	            if (loadImage != null && !loadImage.isEmpty()) {
//	                String uploadDir = "uploads/driver-load-images/";
//	                Files.createDirectories(Paths.get(uploadDir));
//	                String fileName = System.currentTimeMillis() + "_" + loadImage.getOriginalFilename();
//	                Path filePath = Paths.get(uploadDir, fileName);
//	                Files.copy(loadImage.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
//	                request.setLoadImagePath("/" + uploadDir + fileName);
//	            }
//
//	            DriverLoadRequest saved = driverLoadRequestRepository.save(request);
//
//	            response.put("success", true);
//	            response.put("message", "Driver load request created successfully");
//	            response.put("driverLoadRequestId", saved.getId());
//	        } catch (Exception e) {
//	            response.put("success", false);
//	            response.put("message", e.getMessage());
//	        }
//	        return response;
//	    }
//
//	    public Map<String, Object> getDriverLoadRequests(Long driverId) {
//	        Map<String, Object> response = new HashMap<>();
//	        List<DriverLoadRequest> list = driverLoadRequestRepository.findByDriverId(driverId);
//	        response.put("success", true);
//	        response.put("count", list.size());
//	        response.put("loadRequests", list);
//	        return response;
//	    }
//	
//
//
//	
//
//
//	 
//	}
package com.example.TruckBookingApp.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.TruckBookingApp.model.Driver;
import com.example.TruckBookingApp.model.DriverLoadRequest;
import com.example.TruckBookingApp.model.Trip;
import com.example.TruckBookingApp.model.LoadRequest;
import com.example.TruckBookingApp.repository.DriverLoadRequestRepository;
import com.example.TruckBookingApp.repository.DriverRepository;
import com.example.TruckBookingApp.repository.LoadRequestRepository;
import com.example.TruckBookingApp.repository.TripRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class DriverService {

    private final DriverRepository driverRepository;
    private final TripRepository tripRepository;
    private final LoadRequestRepository loadRequestRepository;
    private final DriverLoadRequestRepository driverLoadRequestRepository;

    private final String uploadDir = "C:/TruckAppUploads/driver-load-images/";

    @Autowired
    public DriverService(
            DriverRepository driverRepository,
            TripRepository tripRepository,
            LoadRequestRepository loadRequestRepository,
            DriverLoadRequestRepository driverLoadRequestRepository
    ) {
        this.driverRepository = driverRepository;
        this.tripRepository = tripRepository;
        this.loadRequestRepository = loadRequestRepository;
        this.driverLoadRequestRepository = driverLoadRequestRepository;
    }

    // ================== REGISTER DRIVER ==================
    public Driver registerDriver(
            String fullName, String phoneNumber, String email, String password,
            String licenseNumber, String rcNumber, String insuranceNumber,
            String truckNumber, String truckType, String truckMake, String truckModel,
            String truckYear, String truckColor, String truckCapacity, String fuelType,
            String address,
            MultipartFile driverPhoto, MultipartFile licenseImage,
            MultipartFile rcBook, MultipartFile insuranceDoc, MultipartFile truckImage
    ) throws IOException {

        if (driverRepository.existsByPhoneNumber(phoneNumber))
            throw new RuntimeException("Phone number already exists");
        if (driverRepository.existsByEmail(email))
            throw new RuntimeException("Email already exists");
        if (driverRepository.existsByLicenseNumber(licenseNumber))
            throw new RuntimeException("License already exists");
        if (driverRepository.existsByTruckNumber(truckNumber))
            throw new RuntimeException("Truck already exists");

        Driver driver = new Driver();
        driver.setFullName(fullName);
        driver.setPhoneNumber(phoneNumber);
        driver.setEmail(email);
        driver.setPassword(password);
        driver.setAddress(address);
        driver.setRegisteredAt(LocalDateTime.now());
        driver.setLicenseNumber(licenseNumber);
        driver.setRcNumber(rcNumber);
        driver.setInsuranceNumber(insuranceNumber);
        driver.setTruckNumber(truckNumber);
        driver.setTruckType(truckType);
        driver.setTruckMake(truckMake);
        driver.setTruckModel(truckModel);
        driver.setTruckYear(truckYear);
        driver.setTruckColor(truckColor);
        driver.setTruckCapacity(truckCapacity);
        driver.setFuelType(fuelType);

        // Upload files
        driver.setDriverPhotoPath(saveFile(driverPhoto));
        driver.setLicenseImagePath(saveFile(licenseImage));
        driver.setRcBookPath(saveFile(rcBook));
        driver.setInsurancePath(saveFile(insuranceDoc));
        driver.setTruckImagePath(saveFile(truckImage));

        driver.setStatus("PENDING");
        driver.setRating(0.0);
        driver.setTotalTrips(0);
        driver.setCompletedTrips(0);
        driver.setTotalEarnings(0.0);

        return driverRepository.save(driver);
    }

    // ================== DRIVER LOGIN ==================
    public Driver login(String phoneNumber, String password) {
        Driver driver = driverRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new RuntimeException("Driver not found"));
        if (!driver.getPassword().equals(password))
            throw new RuntimeException("Invalid password");
        return driver;
    }

    // ================== SAVE FILE ==================
    private String saveFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(uploadDir, fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        return fileName;
    }
 // ====================== CREATE LOAD REQUEST ===================== //

    @Transactional
    public Map<String, Object> createDriverLoadRequest(
            Long driverId,
            String phoneNumber,
            Double bidAmount,
            String truckType,
            Double truckCapacity,
            String truckNumber,
            String startLocation,
            String endLocation,
            String loadType,
            Double weight,
            LocalDate startDate,
            LocalDate endDate,
            LocalTime startTime,
            LocalTime endTime,
            Boolean immediateTrip,
            String message,
            MultipartFile truckImage
    ) {
        // 🔹 FIND DRIVER
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found with id: " + driverId));

        // 🔹 CREATE LOAD REQUEST
        DriverLoadRequest loadRequest = new DriverLoadRequest();
        loadRequest.setDriver(driver);
        loadRequest.setPhoneNumber(phoneNumber);

        // 🔹 SET DRIVER NAME FROM DRIVER ENTITY
        loadRequest.setDriverName(driver.getFullName()); // ✅ This fixes null issue

        // 🔹 TRUCK INFO
        loadRequest.setTruckType(truckType);
        loadRequest.setTruckCapacity(truckCapacity);
        loadRequest.setTruckNumber(truckNumber);

        // 🔹 LOCATION
        loadRequest.setStartLocation(startLocation);
        loadRequest.setEndLocation(endLocation);

        // 🔹 LOAD DETAILS
        loadRequest.setLoadType(loadType);
        loadRequest.setWeight(weight);
        loadRequest.setBidAmount(bidAmount);

        // 🔹 DATE & TIME
        loadRequest.setStartDate(startDate);
        loadRequest.setEndDate(endDate);
        loadRequest.setStartTime(startTime);
        loadRequest.setEndTime(endTime);

        // 🔹 IMMEDIATE TRIP
        loadRequest.setImmediateTrip(immediateTrip != null && immediateTrip);

        // 🔹 MESSAGE
        loadRequest.setMessage(message != null ? message : "");

        // 🔹 IMAGE UPLOAD
        if (truckImage != null && !truckImage.isEmpty()) {
            try {
                String uploadDir = "C:/TruckAppUploads/";
                String fileName = System.currentTimeMillis() + "_" + truckImage.getOriginalFilename();

                Path filePath = Paths.get(uploadDir, fileName);
                Files.createDirectories(filePath.getParent());
                truckImage.transferTo(filePath.toFile());

                loadRequest.setTruckImagePath("/uploads/" + fileName);
            } catch (Exception e) {
                throw new RuntimeException("Failed to upload truck image", e);
            }
        }

        // 🔹 SAVE TO DB
        DriverLoadRequest savedRequest = loadRequestRepository.save(loadRequest);

        // 🔹 RESPONSE
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("loadRequestId", savedRequest.getId());
        response.put("message", "Driver load request created successfully");

        return response;
    }





 // ================= GET DRIVER LOAD REQUESTS =================
    public List<DriverLoadRequest> getLoadRequestsByDriver(Long driverId) {
        return driverLoadRequestRepository.findByDriver_Id(driverId);
    }



   

    // ================== UPDATE TRIP STATUS ==================
    public Map<String, Object> updateTripStatus(String tripId, String status) {
        Map<String, Object> response = new HashMap<>();
        Trip trip = tripRepository.findByTripId(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));
        trip.setTripStatus(status);
        tripRepository.save(trip);
        response.put("success", true);
        response.put("message", "Trip status updated successfully");
        response.put("tripId", trip.getTripId());
        response.put("status", trip.getTripStatus());
        return response;
    }

    // ================== UPDATE DRIVER LOCATION ==================
    public Map<String, Object> updateLocation(Long driverId, Double lat, Double lng, String location) {
        Map<String, Object> response = new HashMap<>();
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found"));
        driver.setCurrentLatitude(lat);
        driver.setCurrentLongitude(lng);
        driver.setCurrentLocation(location);
        driverRepository.save(driver);
        response.put("success", true);
        response.put("message", "Location updated successfully");
        return response;
    }

    // ================== GET DRIVER PROFILE ==================
    public Map<String, Object> getDriverProfile(Long driverId) {
        Map<String, Object> response = new HashMap<>();
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found"));

        Map<String, Object> profile = new HashMap<>();
        profile.put("driverId", driver.getId());
        profile.put("fullName", driver.getFullName());
        profile.put("phoneNumber", driver.getPhoneNumber());
        profile.put("email", driver.getEmail());
        profile.put("address", driver.getAddress());
        profile.put("status", driver.getStatus());
        profile.put("licenseNumber", driver.getLicenseNumber());
        profile.put("rcNumber", driver.getRcNumber());
        profile.put("insuranceNumber", driver.getInsuranceNumber());
        profile.put("truckNumber", driver.getTruckNumber());
        profile.put("truckType", driver.getTruckType());
        profile.put("truckCapacity", driver.getTruckCapacity());
        profile.put("truckMake", driver.getTruckMake());
        profile.put("truckModel", driver.getTruckModel());
        profile.put("truckYear", driver.getTruckYear());
        profile.put("truckColor", driver.getTruckColor());
        profile.put("fuelType", driver.getFuelType());
        profile.put("rating", driver.getRating());
        profile.put("totalTrips", driver.getTotalTrips());
        profile.put("completedTrips", driver.getCompletedTrips());
        profile.put("totalEarnings", driver.getTotalEarnings());
        profile.put("driverPhotoPath", driver.getDriverPhotoPath());
        profile.put("licenseImagePath", driver.getLicenseImagePath());
        profile.put("rcBookPath", driver.getRcBookPath());
        profile.put("insurancePath", driver.getInsurancePath());
        profile.put("truckImagePath", driver.getTruckImagePath());

        response.put("success", true);
        response.put("profile", profile);
        return response;
    }


 // ================== GET ASSIGNED TRIPS ==================
    public Map<String, Object> getAssignedTrips(Long driverId) {

        Map<String, Object> response = new HashMap<>();
        List<Trip> trips = tripRepository.findByDriver_Id(driverId);
        List<Map<String, Object>> tripList = new ArrayList<>();

        for (Trip trip : trips) {

            if (trip.getLoadRequest() != null) {

                Map<String, Object> tripMap = new HashMap<>();

                tripMap.put("tripId", trip.getTripId());
                tripMap.put("pickup", trip.getLoadRequest().getPickupLocation());
                tripMap.put("drop", trip.getLoadRequest().getDropLocation());
                tripMap.put("loadType", trip.getLoadRequest().getLoadType());
                tripMap.put("weight", trip.getLoadRequest().getWeight());
                tripMap.put("status", trip.getTripStatus());

                // ✅ CUSTOMER DETAILS
                if (trip.getLoadRequest().getCustomer() != null) {
                    tripMap.put("customerName", trip.getLoadRequest().getCustomer().getName());
                    tripMap.put("customerPhoneNumber", trip.getLoadRequest().getCustomer().getPhoneNumber());
                }

                // ✅ LOAD IMAGE - Use LAN IP
                if (trip.getLoadRequest().getLoadImagePath() != null) {
                    String lanIP = "192.168.1.11"; // replace with your PC's IP
                    String imagePath = trip.getLoadRequest().getLoadImagePath();
                    // remove double slashes if any
                    imagePath = imagePath.replaceAll("^/+", ""); 
                    tripMap.put("loadImage", "http://" + lanIP + ":8080/" + imagePath);
                } else {
                    tripMap.put("loadImage", null);
                }

                tripList.add(tripMap);
            }
        }

        response.put("success", true);
        response.put("trips", tripList);
        return response;
    }

}

	

	






