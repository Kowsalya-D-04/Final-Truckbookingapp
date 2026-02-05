package com.example.TruckBookingApp.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.TruckBookingApp.model.Customer;
import com.example.TruckBookingApp.model.Driver;
import com.example.TruckBookingApp.model.DriverLoadRequest;
import com.example.TruckBookingApp.model.Trip;
import com.example.TruckBookingApp.repository.CustomerRepository;
import com.example.TruckBookingApp.repository.DriverRepository;
import com.example.TruckBookingApp.repository.TripRepository;
import com.example.TruckBookingApp.service.AdminService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    @Autowired
    private CustomerRepository  customerRepository;
    @Autowired
    private TripRepository  tripRepository;
    @Autowired
    private DriverRepository  driverRepository;
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> adminLogin(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");
        Map<String, Object> response = adminService.adminLogin(username, password);
        return getResponseEntity(response);
    }
    
    @GetMapping("/dashboard/summary")
    public ResponseEntity<Map<String, Object>> getDashboardSummary() {
        Map<String, Object> response = adminService.getDashboardSummary();
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/load-requests/pending")
    public ResponseEntity<Map<String, Object>> getPendingLoadRequests() {
        Map<String, Object> response = adminService.getPendingLoadRequests();
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/drivers")
    public ResponseEntity<Map<String, Object>> getAllDrivers() {
        Map<String, Object> response = adminService.getAllDrivers();
        return ResponseEntity.ok(response);
    }
 // Approve driver
    @PutMapping("/drivers/{id}/approve")
    public ResponseEntity<Map<String, Object>> approveDriver(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Driver not found"));
            
            driver.setStatus("ACTIVE");
            driverRepository.save(driver);
            
            response.put("success", true);
            response.put("message", "Driver approved successfully");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Reject driver
    @PutMapping("/drivers/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectDriver(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Driver not found"));
            
            driver.setStatus("REJECTED");
            driverRepository.save(driver);
            
            response.put("success", true);
            response.put("message", "Driver rejected successfully");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // Block driver
    @PutMapping("/drivers/{id}/block")
    public ResponseEntity<Map<String, Object>> blockDriver(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Driver not found"));
            
            driver.setStatus("BLOCKED");
            driverRepository.save(driver);
            
            response.put("success", true);
            response.put("message", "Driver blocked successfully");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    @PutMapping("/drivers/{id}/edit")
    public ResponseEntity<Map<String, Object>> editDriver(
            @PathVariable Long id,

            @RequestParam String fullName,
            @RequestParam String phoneNumber,
            @RequestParam String email,
            @RequestParam String licenseNumber,
            @RequestParam String rcNumber,
            @RequestParam String insuranceNumber,
            @RequestParam String truckNumber,
            @RequestParam String truckType,
            @RequestParam String truckMake,
            @RequestParam String truckModel,
            @RequestParam String truckColor,
            @RequestParam String truckYear,
            @RequestParam String truckCapacity,
            @RequestParam String fuelType,
            @RequestParam String address,

            @RequestParam(required = false) MultipartFile driverPhoto,
            @RequestParam(required = false) MultipartFile licenseImage,
            @RequestParam(required = false) MultipartFile rcBook,
            @RequestParam(required = false) MultipartFile insuranceFile,
            @RequestParam(required = false) MultipartFile truckImage
    ) throws IOException {

        Map<String, Object> response = new HashMap<>();

        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Driver not found"));

        // ================== UPDATE TEXT FIELDS ==================
        driver.setFullName(fullName);
        driver.setPhoneNumber(phoneNumber);
        driver.setEmail(email);
        driver.setLicenseNumber(licenseNumber);
        driver.setRcNumber(rcNumber);
        driver.setInsuranceNumber(insuranceNumber);
        driver.setTruckNumber(truckNumber);
        driver.setTruckType(truckType);
        driver.setTruckMake(truckMake);
        driver.setTruckModel(truckModel);
        driver.setTruckColor(truckColor);
        driver.setTruckYear(truckYear);
        driver.setTruckCapacity(truckCapacity);
        driver.setFuelType(fuelType);
        driver.setAddress(address);

        // ================== UPDATE FILES (ONLY IF SENT) ==================
        if (driverPhoto != null && !driverPhoto.isEmpty()) {
            driver.setDriverPhotoPath(saveFile(driverPhoto));
        }

        if (licenseImage != null && !licenseImage.isEmpty()) {
            driver.setLicenseImagePath(saveFile(licenseImage));
        }

        if (rcBook != null && !rcBook.isEmpty()) {
            driver.setRcBookPath(saveFile(rcBook));
        }

        if (insuranceFile != null && !insuranceFile.isEmpty()) {
            driver.setInsurancePath(saveFile(insuranceFile));
        }

        if (truckImage != null && !truckImage.isEmpty()) {
            driver.setTruckImagePath(saveFile(truckImage));
        }

        driverRepository.save(driver);

        // ================== RESPONSE ==================
        response.put("success", true);
        response.put("message", "Driver updated successfully");

        return ResponseEntity.ok(response);
    }

    private String saveFile(MultipartFile insuranceFile) {
		// TODO Auto-generated method stub
		return null;
	}

	// Delete driver
    @DeleteMapping("/drivers/{id}")
    public ResponseEntity<Map<String, Object>> deleteDriver(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            if (!driverRepository.existsById(id)) {
                response.put("success", false);
                response.put("message", "Driver not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            driverRepository.deleteById(id);
            
            response.put("success", true);
            response.put("message", "Driver deleted successfully");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    @GetMapping("/customers")
    public ResponseEntity<Map<String, Object>> getAllCustomers() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<Customer> customers = customerRepository.findAll();
            List<Map<String, Object>> customerList = new ArrayList<>();
            
            for (Customer customer : customers) {
                Map<String, Object> customerMap = new HashMap<>();
                customerMap.put("id", customer.getId());
                customerMap.put("name", customer.getName());
                customerMap.put("phone", customer.getPhoneNumber()); // Changed from phoneNumber to phone
                customerMap.put("email", customer.getEmail());
                customerMap.put("address", customer.getAddress());
                customerMap.put("totalBookings", customer.getTotalBookings());
                customerMap.put("totalSpent", customer.getTotalSpent());
                customerMap.put("status", customer.getStatus()); // Add status field
                customerMap.put("registeredAt", customer.getRegisteredAt());
                customerList.add(customerMap);
            }
            
            response.put("success", true);
            response.put("customers", customerList);
            response.put("count", customerList.size());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error fetching customers: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    
    // ✅ GET CUSTOMER BY ID
    @GetMapping("/customers/{id}")
    public ResponseEntity<Map<String, Object>> getCustomerById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Optional<Customer> customerOptional = customerRepository.findById(id);
            if (!customerOptional.isPresent()) {
                response.put("success", false);
                response.put("message", "Customer not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            Customer customer = customerOptional.get();
            Map<String, Object> customerData = new HashMap<>();
            customerData.put("id", customer.getId());
            customerData.put("name", customer.getName());
            customerData.put("phoneNumber", customer.getPhoneNumber());
            customerData.put("email", customer.getEmail());
            customerData.put("address", customer.getAddress());
            customerData.put("totalBookings", customer.getTotalBookings());
            customerData.put("totalSpent", customer.getTotalSpent());
            customerData.put("registeredAt", customer.getRegisteredAt());
            
            response.put("success", true);
            response.put("customer", customerData);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    // ✅ CREATE NEW CUSTOMER
    @PostMapping("/customers")
    public ResponseEntity<Map<String, Object>> createCustomer(@RequestBody Map<String, Object> customerData) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Validate required fields
            String name = (String) customerData.get("name");
            String phone = (String) customerData.get("phone");
            String email = (String) customerData.get("email");
            String address = (String) customerData.get("address");
            String password = (String) customerData.get("password");
            
            // Validation checks
            if (name == null || name.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Name is required");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            if (phone == null || phone.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Phone number is required");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            if (email == null || email.trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "Email is required");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            // Clean phone number (remove spaces, special characters)
            String phoneNumber = phone.replaceAll("[^0-9]", "");
            
            // Phone number validation (Indian numbers: 10 digits)
            if (phoneNumber.length() != 10) {
                response.put("success", false);
                response.put("message", "Phone number must be 10 digits");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            // Email validation
            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                response.put("success", false);
                response.put("message", "Invalid email format");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            // Check if phone already exists
            if (customerRepository.existsByPhoneNumber(phoneNumber)) {
                response.put("success", false);
                response.put("message", "Phone number already registered");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }
            
            // Check if email already exists
            if (customerRepository.existsByEmail(email)) {
                response.put("success", false);
                response.put("message", "Email already registered");
                return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
            }
            
            // Create new customer
            Customer customer = new Customer();
            customer.setName(name.trim());
            customer.setPhoneNumber(phoneNumber); // Use cleaned phone number
            customer.setEmail(email.trim().toLowerCase());
            customer.setAddress(address != null ? address.trim() : "");
            customer.setPassword(password != null && !password.trim().isEmpty() ? password.trim() : "default123");
            customer.setTotalBookings(0);
            customer.setTotalSpent(0.0);
            customer.setStatus("active"); // Or "pending" as per your requirement
            
            Customer savedCustomer = customerRepository.save(customer);
            
            // Prepare response
            Map<String, Object> customerResponse = new HashMap<>();
            customerResponse.put("id", savedCustomer.getId());
            customerResponse.put("name", savedCustomer.getName());
            customerResponse.put("phone", savedCustomer.getPhoneNumber()); // Return as "phone"
            customerResponse.put("email", savedCustomer.getEmail());
            customerResponse.put("address", savedCustomer.getAddress());
            customerResponse.put("totalBookings", savedCustomer.getTotalBookings());
            customerResponse.put("totalSpent", savedCustomer.getTotalSpent());
            customerResponse.put("status", savedCustomer.getStatus());
            customerResponse.put("registeredAt", savedCustomer.getRegisteredAt());
            
            response.put("success", true);
            response.put("message", "Customer created successfully");
            response.put("customer", customerResponse);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            e.printStackTrace(); // Log the error
            response.put("success", false);
            response.put("message", "Error creating customer: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /// ✅ APPROVE CUSTOMER
@PutMapping("/customers/{id}/approve")
public ResponseEntity<Map<String, Object>> approveCustomer(@PathVariable Long id) {
    Map<String, Object> response = new HashMap<>();
    
    try {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Customer not found"));
        
        customer.setStatus("approved");
        customerRepository.save(customer);
        
        response.put("success", true);
        response.put("message", "Customer approved successfully");
        response.put("status", "approved");
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        e.printStackTrace();
        response.put("success", false);
        response.put("message", "Error: " + e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}

// ✅ BLOCK CUSTOMER
@PutMapping("/customers/{id}/block")
public ResponseEntity<Map<String, Object>> blockCustomer(@PathVariable Long id) {
    Map<String, Object> response = new HashMap<>();
    
    try {
        Customer customer = customerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Customer not found"));
        
        // Toggle block/unblock
        String newStatus = "blocked".equals(customer.getStatus()) ? "active" : "blocked";
        customer.setStatus(newStatus);
        customerRepository.save(customer);
        
        String action = "blocked".equals(newStatus) ? "blocked" : "unblocked";
        response.put("success", true);
        response.put("message", "Customer " + action + " successfully");
        response.put("status", newStatus);
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        e.printStackTrace();
        response.put("success", false);
        response.put("message", "Error: " + e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}

// ✅ DELETE CUSTOMER
@DeleteMapping("/customers/{id}")
public ResponseEntity<Map<String, Object>> deleteCustomer(@PathVariable Long id) {
    Map<String, Object> response = new HashMap<>();
    
    try {
        if (!customerRepository.existsById(id)) {
            response.put("success", false);
            response.put("message", "Customer not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        
        customerRepository.deleteById(id);
        
        response.put("success", true);
        response.put("message", "Customer deleted successfully");
        return ResponseEntity.ok(response);
        
    } catch (Exception e) {
        e.printStackTrace();
        response.put("success", false);
        response.put("message", "Error: " + e.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
    @PostMapping("/assign/{loadRequestId}")
    public ResponseEntity<Map<String, Object>> assignDriverToLoad(
            @PathVariable String loadRequestId,
            @RequestBody Map<String, Object> requestBody) {

        try {
            Long driverId = Long.valueOf(requestBody.get("driverId").toString());
            Map<String, Object> response =
                    adminService.assignDriverToLoad(loadRequestId, driverId);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "success", false,
                            "message", e.getMessage()
                    ));
        }
    }
 @GetMapping("/payments")
    public ResponseEntity<Map<String, Object>> getAllPayments() {
        Map<String, Object> response = adminService.getAllPayments();
        return ResponseEntity.ok(response);
    }
    
    private ResponseEntity<Map<String, Object>> getResponseEntity(Map<String, Object> response) {
        boolean success = (boolean) response.get("success");
        if (success) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
    @GetMapping("/trips")
    public ResponseEntity<?> getAllTrips() {
        try {
            List<Trip> trips = adminService.getAllTrips();
            if (trips.isEmpty()) {
                return ResponseEntity.ok(Map.of("message", "No trips found"));
            }
            return ResponseEntity.ok(trips);
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(Map.of("message", "Error fetching trips", "error", e.getMessage()));
        }
    }
  
    
//driver load request
     
    
     public AdminController(AdminService adminService) {
            this.adminService = adminService;
        }

        // ✅ Get all driver load requests
        // GET /api/admin/driver-load-requests
        @GetMapping("/driver-load-requests")
        public ResponseEntity<List<DriverLoadRequest>> getAllDriverLoadRequests() {
            List<DriverLoadRequest> requests = adminService.getAllDriverLoadRequests();

            System.out.println("Fetched " + (requests != null ? requests.size() : 0) + " driver load requests");

            if (requests == null) {
                requests = new ArrayList<>();
            }

            return ResponseEntity.ok(requests);
        }

        // ✅ Approve a load request
        // PUT /api/admin/driver-load-requests/{id}/approve
        @PutMapping("/driver-load-requests/{id}/approve")
        public ResponseEntity<DriverLoadRequest> approveLoadRequest(@PathVariable Long id) {
            DriverLoadRequest updated = adminService.approveDriverLoadRequest(id);

            if (updated == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(updated);
        }

        // ✅ Reject a load request
        // PUT /api/admin/driver-load-requests/{id}/reject
        @PutMapping("/driver-load-requests/{id}/reject")
        public ResponseEntity<DriverLoadRequest> rejectLoadRequest(@PathVariable Long id) {
            DriverLoadRequest updated = adminService.rejectDriverLoadRequest(id);

            if (updated == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(updated);
        }
    
///Admin assignload
      
     

            // ===============================
            // Assign Customer Load to Driver
            // ===============================
//            @PostMapping("/assign/customer-to-driver")
//            public ResponseEntity<Map<String, Object>> assignCustomerToDriver(
//                    @RequestBody Map<String, Object> requestBody
//            ) {
//                try {
//                    Long customerLoadId = Long.valueOf(requestBody.get("customerLoadId").toString());
//                    Long driverLoadRequestId = Long.valueOf(requestBody.get("driverLoadRequestId").toString());
//
//                    Map<String, Object> response = adminService.assignCustomerToDriver(customerLoadId, driverLoadRequestId);
//                    return ResponseEntity.ok(response);
//
//                } catch (NumberFormatException e) {
//                    return ResponseEntity.badRequest().body(Map.of(
//                            "success", false,
//                            "message", "Invalid customerLoadId or driverLoadRequestId"
//                    ));
//                } catch (Exception e) {
//                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
//                            "success", false,
//                            "message", e.getMessage()
//                    ));
//                }
//            }
        @PostMapping("/assign/customer-to-driver")
        public ResponseEntity<Map<String, Object>> assignCustomerToDriver(
                @RequestBody Map<String, Object> requestBody
        ) {
            try {
                Long customerLoadId = Long.valueOf(requestBody.get("customerLoadId").toString());
                Long driverLoadRequestId = Long.valueOf(requestBody.get("driverLoadRequestId").toString());

                Map<String, Object> response = adminService.assignCustomerToDriver(customerLoadId, driverLoadRequestId);
                return ResponseEntity.ok(response);

            } catch (NumberFormatException e) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "message", "Invalid customerLoadId or driverLoadRequestId"
                ));
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                        "success", false,
                        "message", e.getMessage()
                ));
            }
        }


            // ===============================
            // Assign Driver Load to Customer
            // ===============================
//            @PostMapping("/assign/driver-to-customer")
//            public ResponseEntity<Map<String, Object>> assignDriverToCustomer(
//                    @RequestBody Map<String, Object> requestBody
//            ) {
//                try {
//                    Long driverLoadRequestId = Long.valueOf(requestBody.get("driverLoadRequestId").toString());
//                    Long customerLoadId = Long.valueOf(requestBody.get("customerLoadId").toString());
//
//                    Map<String, Object> response = adminService.assignDriverToCustomer(driverLoadRequestId, customerLoadId);
//                    return ResponseEntity.ok(response);
//
//                } catch (NumberFormatException e) {
//                    return ResponseEntity.badRequest().body(Map.of(
//                            "success", false,
//                            "message", "Invalid driverLoadRequestId or customerLoadId"
//                    ));
//                } catch (Exception e) {
//                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
//                            "success", false,
//                            "message", e.getMessage()
//                    ));
//                }
//            }
        }        