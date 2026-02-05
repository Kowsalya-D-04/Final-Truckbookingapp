package com.example.TruckBookingApp.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.TruckBookingApp.model.Customer;
import com.example.TruckBookingApp.model.Driver;
import com.example.TruckBookingApp.model.DriverLoadRequest;
import com.example.TruckBookingApp.model.LoadRequest;
import com.example.TruckBookingApp.model.Payment;
import com.example.TruckBookingApp.model.Trip;
import com.example.TruckBookingApp.repository.CustomerRepository;
import com.example.TruckBookingApp.repository.DriverLoadRequestRepository;
import com.example.TruckBookingApp.repository.DriverRepository;
import com.example.TruckBookingApp.repository.LoadRequestRepository;
import com.example.TruckBookingApp.repository.PaymentRepository;
import com.example.TruckBookingApp.repository.TripRepository;

import java.io.File;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class AdminService {
    
    @Autowired private CustomerRepository customerRepository;
    @Autowired private DriverRepository driverRepository;
    @Autowired private LoadRequestRepository loadRequestRepository;
    @Autowired private TripRepository tripRepository;
    @Autowired private PaymentRepository paymentRepository;
    
    // Admin Login (Hardcoded)
    public Map<String, Object> adminLogin(String username, String password) {
        Map<String, Object> response = new HashMap<>();
        
        if ("admin".equals(username) && "admin123".equals(password)) {
            response.put("success", true);
            response.put("message", "Admin login successful");
            response.put("token", "admin-token-" + System.currentTimeMillis());
        } else {
            response.put("success", false);
            response.put("message", "Invalid admin credentials");
        }
        
        return response;
    }
    
    // Dashboard Summary
    public Map<String, Object> getDashboardSummary() {
        Map<String, Object> response = new HashMap<>();
        
        long totalCustomers = customerRepository.count();
        long totalDrivers = driverRepository.count();
        long pendingDrivers = driverRepository.countByStatus("PENDING");
        long activeDrivers = driverRepository.countByStatus("ACTIVE");
        
        long pendingRequests = loadRequestRepository.countByStatus("PENDING");
        long activeTrips = tripRepository.countByStatus("IN_PROGRESS");
        long completedTrips = tripRepository.countByStatus("COMPLETED");
        
        Double totalRevenue = paymentRepository.getTotalRevenue();
        if (totalRevenue == null) totalRevenue = 0.0;
        
        response.put("success", true);
        response.put("totalCustomers", totalCustomers);
        response.put("totalDrivers", totalDrivers);
        response.put("pendingDrivers", pendingDrivers);
        response.put("activeDrivers", activeDrivers);
        response.put("pendingRequests", pendingRequests);
        response.put("activeTrips", activeTrips);
        response.put("completedTrips", completedTrips);
        response.put("totalRevenue", totalRevenue);
        
        return response;
    }
    
    // Get customer Pending Load Requests
    public Map<String, Object> getPendingLoadRequests() {
        Map<String, Object> response = new HashMap<>();
        
        List<LoadRequest> requests = loadRequestRepository.findPendingRequests();
        List<Map<String, Object>> requestList = new ArrayList<>();
        
        for (LoadRequest request : requests) {
            Map<String, Object> reqMap = new HashMap<>();
            reqMap.put("requestId", request.getId());
            reqMap.put("customer", request.getCustomer().getName());
            reqMap.put("pickup", request.getPickupLocation());
            reqMap.put("drop", request.getDropLocation());
            reqMap.put("loadType", request.getLoadType());
            reqMap.put("weight", request.getWeight());
            reqMap.put("createdAt", request.getCreatedAt());
            requestList.add(reqMap);
        }
        
        response.put("success", true);
        response.put("requests", requestList);
        
        return response;
    }
    //get drivers
    private final String uploadBaseUrl = "http://localhost:8080/files/";
    public Map<String, Object> getAllDrivers() {

        Map<String, Object> response = new HashMap<>();
        List<Driver> drivers = driverRepository.findAll();
        List<Map<String, Object>> driverList = new ArrayList<>();

        for (Driver driver : drivers) {

            Map<String, Object> d = new HashMap<>();

            // 🔹 BASIC
            d.put("driverId", driver.getId());
            d.put("fullName", driver.getFullName());
            d.put("phoneNumber", driver.getPhoneNumber());
            d.put("email", driver.getEmail());
            d.put("address", driver.getAddress());
            d.put("status", driver.getStatus());
            d.put("registeredAt", driver.getRegisteredAt());

            // 🔹 LICENSE / DOCUMENT
            d.put("licenseNumber", driver.getLicenseNumber());
            d.put("rcNumber", driver.getRcNumber());
            d.put("insuranceNumber", driver.getInsuranceNumber());

            // 🔹 TRUCK DETAILS (16 TEXT FIELDS ✔️)
            d.put("truckNumber", driver.getTruckNumber());
            d.put("truckType", driver.getTruckType());
            d.put("truckCapacity", driver.getTruckCapacity());
            d.put("truckMake", driver.getTruckMake());
            d.put("truckModel", driver.getTruckModel());
            d.put("truckYear", driver.getTruckYear());
            d.put("truckColor", driver.getTruckColor());
            d.put("fuelType", driver.getFuelType());

            // 🔹 STATS
            d.put("rating", driver.getRating());
            d.put("totalTrips", driver.getTotalTrips());
            d.put("completedTrips", driver.getCompletedTrips());
            d.put("totalEarnings", driver.getTotalEarnings());

         // 🔥 FILE URLS (5)
            d.put("driverPhotoUrl",
                    buildFileUrl(driver.getDriverPhotoPath(), "default-driver.png"));

            d.put("licenseImageUrl",
                    buildFileUrl(driver.getLicenseImagePath(), "default-license.png"));

            d.put("rcBookUrl",
                    buildFileUrl(driver.getRcBookPath(), "default-rc.png"));

            d.put("insuranceUrl",
                    buildFileUrl(driver.getInsurancePath(), "default-insurance.png"));

            d.put("truckImageUrl",
                    buildFileUrl(driver.getTruckImagePath(), "default-truck.png"));


            driverList.add(d);
        }

        response.put("success", true);
        response.put("drivers", driverList);

        return response;
    }

 // ✅ CORRECT VERSION - Replace your entire method
    private String buildFileUrl(String filePath, String defaultFileName) {
        // Debug
        System.out.println("[buildFileUrl] Input: '" + filePath + "'");
        
        if (filePath == null || filePath.isEmpty() || filePath.trim().isEmpty()) {
            System.out.println("[buildFileUrl] Using default: " + defaultFileName);
            return uploadBaseUrl + defaultFileName;
        }
        
        String fileName = filePath;
        
        // Handle Windows path: C:/TruckAppUploads/filename.jpg
        if (fileName.contains("\\")) {
            fileName = fileName.substring(fileName.lastIndexOf("\\") + 1);
        }
        
        // Handle forward slash path
        if (fileName.contains("/")) {
            fileName = fileName.substring(fileName.lastIndexOf("/") + 1);
        }
        
        // Remove "uploaded" or other text
        if (fileName.equals("uploaded") || fileName.equals("null")) {
            System.out.println("[buildFileUrl] Invalid filename, using default");
            return uploadBaseUrl + defaultFileName;
        }
        
        System.out.println("[buildFileUrl] Final filename: " + fileName);
        System.out.println("[buildFileUrl] Final URL: " + uploadBaseUrl + fileName);
        
        return uploadBaseUrl + fileName;
    }
    
  // Get All Customers
    public Map<String, Object> getAllCustomers() {
        Map<String, Object> response = new HashMap<>();
        
        List<Customer> customers = customerRepository.findAll();
        List<Map<String, Object>> customerList = new ArrayList<>();
        
        for (Customer customer : customers) {
            Map<String, Object> customerMap = new HashMap<>();
            customerMap.put("customerId", customer.getId());
            customerMap.put("name", customer.getName());
            customerMap.put("phoneNumber", customer.getPhoneNumber());
            customerMap.put("email", customer.getEmail());
            customerMap.put("totalBookings", customer.getTotalBookings());
            customerMap.put("totalSpent", customer.getTotalSpent());
            customerMap.put("registeredAt", customer.getRegisteredAt());
            customerList.add(customerMap);
        }
        
        response.put("success", true);
        response.put("customers", customerList);
        
        return response;
    }

 // AdminService.java-ல் இந்த methods add செய்யவும்:

 // ✅ GET CUSTOMER BY ID
 public Map<String, Object> getCustomerById(Long id) {
     Map<String, Object> response = new HashMap<>();
     
     try {
         Optional<Customer> customerOptional = customerRepository.findById(id);
         if (!customerOptional.isPresent()) {
             response.put("success", false);
             response.put("error", "Customer not found");
             return response;
         }
         
         Customer customer = customerOptional.get();
         Map<String, Object> customerData = new HashMap<>();
         customerData.put("id", customer.getId());
         customerData.put("name", customer.getName());
         customerData.put("phone", customer.getPhoneNumber());
         customerData.put("email", customer.getEmail());
         customerData.put("address", customer.getAddress());
         customerData.put("totalBookings", customer.getTotalBookings());
         customerData.put("totalSpent", customer.getTotalSpent());
         customerData.put("status", customer.getStatus());
         customerData.put("registeredAt", customer.getRegisteredAt());
         
         response.put("success", true);
         response.put("customer", customerData);
         return response;
         
     } catch (Exception e) {
         response.put("success", false);
         response.put("error", "Failed to fetch customer: " + e.getMessage());
         return response;
     }
 }

 // ✅ UPDATE CUSTOMER
 public Map<String, Object> updateCustomer(Long id, Map<String, Object> customerData) {
     Map<String, Object> response = new HashMap<>();
     
     try {
         Optional<Customer> customerOptional = customerRepository.findById(id);
         if (!customerOptional.isPresent()) {
             response.put("success", false);
             response.put("error", "Customer not found");
             return response;
         }
         
         Customer customer = customerOptional.get();
         
         // Update fields if provided
         if (customerData.containsKey("name")) {
             customer.setName((String) customerData.get("name"));
         }
         if (customerData.containsKey("email")) {
             customer.setEmail((String) customerData.get("email"));
         }
         if (customerData.containsKey("phone")) {
             customer.setPhoneNumber((String) customerData.get("phone"));
         }
         if (customerData.containsKey("address")) {
             customer.setAddress((String) customerData.get("address"));
         }
         if (customerData.containsKey("password")) {
             customer.setPassword((String) customerData.get("password"));
         }
         if (customerData.containsKey("status")) {
             customer.setStatus((String) customerData.get("status"));
         }
         
         Customer updatedCustomer = customerRepository.save(customer);
         
         response.put("success", true);
         response.put("message", "Customer updated successfully");
         response.put("customer", Map.of(
             "id", updatedCustomer.getId(),
             "name", updatedCustomer.getName(),
             "email", updatedCustomer.getEmail(),
             "phone", updatedCustomer.getPhoneNumber()
         ));
         return response;
         
     } catch (Exception e) {
         response.put("success", false);
         response.put("error", "Failed to update customer: " + e.getMessage());
         return response;
     }
 }

 // ✅ BLOCK/UNBLOCK CUSTOMER
 public Map<String, Object> toggleCustomerBlock(Long id) {
     Map<String, Object> response = new HashMap<>();
     
     try {
         Customer customer = customerRepository.findById(id)
             .orElseThrow(() -> new RuntimeException("Customer not found"));
         
         String currentStatus = customer.getStatus();
         String newStatus = "blocked".equals(currentStatus) ? "active" : "blocked";
         customer.setStatus(newStatus);
         
         customerRepository.save(customer);
         
         response.put("success", true);
         response.put("message", "Customer " + newStatus + " successfully");
         response.put("status", newStatus);
         return response;
         
     } catch (Exception e) {
         response.put("success", false);
         response.put("error", "Failed to update customer status: " + e.getMessage());
         return response;
     }
 }
////assigned load
//    @Transactional
//    public Map<String, Object> assignDriverToLoad(String loadRequestId, Long driverId) {
//
//        LoadRequest load = loadRequestRepository
//                .findByLoadRequestId(loadRequestId)
//                .orElseThrow(() ->
//                        new RuntimeException("Load request not found: " + loadRequestId));
//
//        Driver driver = driverRepository.findById(driverId)
//                .orElseThrow(() ->
//                        new RuntimeException("Driver not found: " + driverId));
//
//        // 1️⃣ Assign driver to load
//        load.setDriver(driver);
//        loadRequestRepository.save(load);
//
//        // 2️⃣ CREATE TRIP 🔥🔥🔥
//        Trip trip = new Trip();
//        trip.setTripId("TRIP-" + System.currentTimeMillis()); // or UUID
//        trip.setDriver(driver);
//        trip.setLoadRequest(load);
//        trip.setDriverName(driver.getFullName());
//        trip.setTripStatus("ASSIGNED");
//
//        tripRepository.save(trip); // 🔥 THIS WAS MISSING
//
//        return Map.of(
//                "success", true,
//                "message", "Driver assigned & trip created successfully",
//                "loadRequestId", loadRequestId,
//                "driverId", driverId,
//                "tripId", trip.getTripId()
//        );
//    }
//
//    
    @Transactional
    public Map<String, Object> assignDriverToLoad(String loadRequestId, Long driverId) {

        LoadRequest load = loadRequestRepository
                .findByLoadRequestId(loadRequestId)
                .orElseThrow(() ->
                        new RuntimeException("Load request not found: " + loadRequestId));

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() ->
                        new RuntimeException("Driver not found: " + driverId));

        // 1️⃣ Assign driver to load
        load.setDriver(driver);
        loadRequestRepository.save(load);

        // 2️⃣ Create trip
        Trip trip = new Trip();
        trip.setTripId("TRIP-" + System.currentTimeMillis());
        trip.setDriver(driver);
        trip.setLoadRequest(load);
        trip.setTripStatus("ASSIGNED");

        tripRepository.save(trip);

        return Map.of(
                "success", true,
                "message", "Driver assigned & trip created successfully",
                "loadRequestId", loadRequestId,
                "driverId", driverId,
                "tripId", trip.getTripId()
        );
    }
    

    // Approve Driver
    public Map<String, Object> approveDriver(Long driverId) {
        Map<String, Object> response = new HashMap<>();
        
        Driver driver = driverRepository.findById(driverId).orElse(null);
        if (driver == null) {
            return errorResponse("Driver not found");
        }
        
        driver.setStatus("ACTIVE");
        driver.setApprovedAt(LocalDateTime.now());
        driver.setApprovedBy("Admin");
        driverRepository.save(driver);
        
        response.put("success", true);
        response.put("message", "Driver approved successfully");
        response.put("driverName", driver.getFullName());
        
        return response;
    }
    
    // Get All Payments
    public Map<String, Object> getAllPayments() {
        Map<String, Object> response = new HashMap<>();
        
        List<Payment> payments = paymentRepository.findAll();
        List<Map<String, Object>> paymentList = new ArrayList<>();
        
        for (Payment payment : payments) {
            Map<String, Object> paymentMap = new HashMap<>();
            paymentMap.put("paymentId", payment.getPaymentId());
            paymentMap.put("amount", payment.getAmount());
            paymentMap.put("paymentMode", payment.getPaymentMode());
            paymentMap.put("paymentStatus", payment.getPaymentStatus());
            paymentMap.put("paymentTime", payment.getPaymentTime());
            
            if (payment.getTrip() != null && payment.getTrip().getLoadRequest() != null) {
                paymentMap.put("customer", payment.getTrip().getLoadRequest().getCustomer().getName());
                paymentMap.put("tripId", payment.getTrip().getTripId());
            }
            
            paymentList.add(paymentMap);
        }
        
        response.put("success", true);
        response.put("payments", paymentList);
        
        return response;
    }
    
    private Map<String, Object> errorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }

	public Map<String, Object> assignDriverToLoad(Long loadIdLong, Long driverId) {
		// TODO Auto-generated method stub
		return null;
	}
 

    // Fetch all trips
    public List<Trip> getAllTrips() {
        return tripRepository.findAll();
    }

    // Optionally: fetch trip by driver_id
    public List<Trip> getTripsByDriverId(Integer driverId) {
        return tripRepository.findByDriver_Id(driverId);
    }

    // Optionally: fetch trips by status
    public List<Trip> getTripsByStatus(String status) {
        return tripRepository.findByStatus(status);
    }

  ///get driver availabiltyloadrequest  

        private final DriverLoadRequestRepository driverLoadRequestRepository;

        public AdminService(DriverLoadRequestRepository driverLoadRequestRepository) {
            this.driverLoadRequestRepository = driverLoadRequestRepository;
        }

        // ✅ Fetch all load requests
        public List<DriverLoadRequest> getAllDriverLoadRequests() {
            return driverLoadRequestRepository.findAll();
        }

        // ✅ Approve a request
        public DriverLoadRequest approveDriverLoadRequest(Long id) {
            Optional<DriverLoadRequest> optional = driverLoadRequestRepository.findById(id);
            if (optional.isPresent()) {
                DriverLoadRequest request = optional.get();
                request.setStatus("APPROVED");
                return driverLoadRequestRepository.save(request);
            }
            return null;
        }

        // ✅ Reject a request
        public DriverLoadRequest rejectDriverLoadRequest(Long id) {
            Optional<DriverLoadRequest> optional = driverLoadRequestRepository.findById(id);
            if (optional.isPresent()) {
                DriverLoadRequest request = optional.get();
                request.setStatus("REJECTED");
                return driverLoadRequestRepository.save(request);
            }
            return null;
        }
 //Assign admin load   

//		public Map<String, Object> assignCustomerToDriver(Long customerLoadId, Long driverLoadRequestId) {
//			// TODO Auto-generated method stub
//			return null;
//		}
      
//        @Transactional
//        public Map<String, Object> assignCustomerToDriver(Long customerLoadId, Long driverLoadRequestId) {
//
//            Map<String, Object> response = new HashMap<>();
//
//            // 0️⃣ Null checks for input IDs
//            if (customerLoadId == null) {
//                response.put("success", false);
//                response.put("message", "customerLoadId is required");
//                return response;
//            }
//            if (driverLoadRequestId == null) {
//                response.put("success", false);
//                response.put("message", "driverLoadRequestId is required");
//                return response;
//            }
//
//            // 1️⃣ Fetch customer load
//            LoadRequest customerLoad = loadRequestRepository.findById(customerLoadId.toString()).orElse(null);
//            if (customerLoad == null) {
//                response.put("success", false);
//                response.put("message", "Customer load not found");
//                return response;
//            }
//
//            // 2️⃣ Fetch driver load request
//            DriverLoadRequest driverLoad = driverLoadRequestRepository.findById(driverLoadRequestId).orElse(null);
//            if (driverLoad == null) {
//                response.put("success", false);
//                response.put("message", "Driver load request not found");
//                return response;
//            }
//
//            // 3️⃣ Fetch driver from driverLoad
//            Driver driver = driverLoad.getDriver();
//            if (driver == null) {
//                response.put("success", false);
//                response.put("message", "Driver not linked with this driver load request");
//                return response;
//            }
//
//            // 4️⃣ Update statuses
//            customerLoad.setStatus("ASSIGNED");
//            driverLoad.setStatus("ASSIGNED");
//            loadRequestRepository.save(customerLoad);
//            driverLoadRequestRepository.save(driverLoad);
//
//            // 5️⃣ Create trip
//            Trip trip = new Trip();
//            trip.setTripId(UUID.randomUUID().toString());
//            trip.setDriver(driver);
//            trip.setLoadRequest(customerLoad);
//            trip.setStatus("ASSIGNED");
//            trip.setPickupTime(LocalDateTime.now());
//
//            tripRepository.save(trip);
//
//            // 6️⃣ Prepare response safely
//            response.put("success", true);
//            response.put("message", "Customer load assigned to driver");
//            response.put("tripId", trip.getTripId() != null ? trip.getTripId() : "");
//            response.put("driverName", driver.getFullName() != null ? driver.getFullName() : "");
//            response.put("customerLoadId", customerLoad.getId() != null ? customerLoad.getId() : "");
//
//            // Optional: include truck info safely
//            response.put("truckNumber", driver.getTruckNumber() != null ? driver.getTruckNumber() : "");
//            response.put("truckImagePath", driver.getTruckImagePath() != null
//                    ? driver.getTruckImagePath().replace("C:/TruckAppUploads", "/uploads")
//                    : "");
//
//            return response;
//        }
        
        @Transactional
        public Map<String, Object> assignCustomerToDriver(Long customerLoadId, Long driverLoadRequestId) {

            Map<String, Object> response = new HashMap<>();

            // 1️⃣ Fetch customer load
            Optional<LoadRequest> customerLoadOpt = loadRequestRepository.findById(customerLoadId.toString());

            if (customerLoadOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Customer load not found");
                return response;
            }
            LoadRequest customerLoad = customerLoadOpt.get();

            // 2️⃣ Fetch driver load request
            Optional<DriverLoadRequest> driverLoadOpt = driverLoadRequestRepository.findById(driverLoadRequestId);
            if (driverLoadOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Driver load request not found");
                return response;
            }
            DriverLoadRequest driverLoad = driverLoadOpt.get();

            // 3️⃣ Validate driverId
            if (driverLoad.getDriverId() == null) {
                response.put("success", false);
                response.put("message", "Driver ID not set in this driver load request");
                return response;
            }

            // 4️⃣ Fetch driver
            Optional<Driver> driverOpt = driverRepository.findById(driverLoad.getDriverId());
            if (driverOpt.isEmpty()) {
                response.put("success", false);
                response.put("message", "Driver not found for the given driver load request");
                return response;
            }
            Driver driver = driverOpt.get();

            // 5️⃣ Update statuses
            customerLoad.setStatus("ASSIGNED");
            driverLoad.setStatus("ASSIGNED");
            loadRequestRepository.save(customerLoad);
            driverLoadRequestRepository.save(driverLoad);

            // 6️⃣ Create trip with UUID
            Trip trip = new Trip();
            trip.setTripId(UUID.randomUUID().toString()); // ✅ unique
            trip.setDriver(driver);
            trip.setLoadRequest(customerLoad);
            trip.setStatus("ASSIGNED");
            trip.setPickupTime(LocalDateTime.now());

            tripRepository.save(trip);

            // 7️⃣ Return success response
            response.put("success", true);
            response.put("message", "Customer load assigned to driver");
            response.put("tripId", trip.getTripId());
            response.put("driverName", driver.getFullName());
            response.put("customerLoadId", customerLoad.getId());

            return response;
        }


        // ===============================
        // Assign Driver Load -> Customer Load
        // ===============================
        @Transactional
        public Map<String, Object> assignDriverToCustomer(Long driverLoadRequestId, Long customerLoadId) {
            return assignCustomerToDriver(customerLoadId, driverLoadRequestId);
        }
}