package com.example.TruckBookingApp.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.example.TruckBookingApp.model.Customer;
import com.example.TruckBookingApp.model.Driver;
import com.example.TruckBookingApp.model.LoadRequest;
import com.example.TruckBookingApp.model.Payment;
import com.example.TruckBookingApp.model.Trip;
import com.example.TruckBookingApp.repository.CustomerRepository;
import com.example.TruckBookingApp.repository.DriverRepository;
import com.example.TruckBookingApp.repository.LoadRequestRepository;
import com.example.TruckBookingApp.repository.PaymentRepository;
import com.example.TruckBookingApp.repository.TripRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;

@Service
@Transactional
public class CustomerService {
    
    @Autowired private CustomerRepository customerRepository;
    @Autowired private LoadRequestRepository loadRequestRepository;
    @Autowired private TripRepository tripRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private DriverRepository driverRepository;
    
    // Customer Registration
   public Map<String, Object> registerCustomer(Map<String, Object> customerData) {
        Map<String, Object> response = new HashMap<>();

        try {
            String phone = (String) customerData.get("phoneNumber");
            String email = (String) customerData.get("email");

            if (customerRepository.existsByPhoneNumber(phone)) {
                return errorResponse("Phone number already registered");
            }
            if (customerRepository.existsByEmail(email)) {
                return errorResponse("Email already registered");
            }

            Customer customer = new Customer();
            customer.setName((String) customerData.get("name"));
            customer.setPhoneNumber(phone);
            customer.setPassword((String) customerData.get("password"));
            customer.setEmail(email);
            customer.setAddress((String) customerData.get("address"));

            Customer savedCustomer = customerRepository.save(customer);

            response.put("success", true);
            response.put("message", "Registration successful");
            response.put("customerId", savedCustomer.getId());
            response.put("name", savedCustomer.getName());

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Registration failed: " + e.getMessage());
        }

        return response;
    }

   
    // Customer Login
    public Map<String, Object> loginCustomer(String phoneNumber, String password) {
        Map<String, Object> response = new HashMap<>();
        
        Customer customer = customerRepository.findByPhoneNumberAndPassword(phoneNumber, password)
                .orElse(null);
        
        if (customer != null) {
            response.put("success", true);
            response.put("message", "Login successful");
            response.put("customerId", customer.getId());
            response.put("name", customer.getName());
            response.put("email", customer.getEmail());
        } else {
            response.put("success", false);
            response.put("message", "Invalid phone number or password");
        }
        
        return response;
    }
    
    // Create Load Request
 // Create Load Request (LOGIN STYLE + CUSTOMER NAME)
    public Map<String, Object> createLoadRequestWithImage(
            String phoneNumber,          // 👈 SAME AS LOGIN
            String customerName,         // 👈 NEW
            String pickupLocation,
            String dropLocation,
            String loadType,
            Double weight,
            Double latitude,
            Double longitude,
            MultipartFile loadImage
    ) {

        Map<String, Object> response = new HashMap<>();

        try {
            // ✅ FIND CUSTOMER USING PHONE NUMBER
            Customer customer = customerRepository.findByPhoneNumber(phoneNumber)
                    .orElse(null);

            if (customer == null) {
                response.put("success", false);
                response.put("message", "Customer not found. Please login again.");
                return response;
            }

            LoadRequest loadRequest = new LoadRequest();
            loadRequest.setCustomer(customer);

            // ✅ CUSTOMER DETAILS
            // if frontend name empty -> DB name use pannum
            if (customerName != null && !customerName.trim().isEmpty()) {
                loadRequest.setCustomerName(customerName);
            } else {
                loadRequest.setCustomerName(customer.getName());
            }

            loadRequest.setCustomerPhone(customer.getPhoneNumber());

            // ✅ LOAD DETAILS
            loadRequest.setPickupLocation(pickupLocation);
            loadRequest.setDropLocation(dropLocation);
            loadRequest.setLoadType(loadType);
            loadRequest.setWeight(weight);

            // ✅ LAT / LNG (OPTIONAL)
            if (latitude != null && longitude != null) {
                loadRequest.setLatitude(latitude);
                loadRequest.setLongitude(longitude);
            }

            // ✅ IMAGE UPLOAD
            if (loadImage != null && !loadImage.isEmpty()) {
                String uploadDir = "uploads/load-request-images/";
                Files.createDirectories(Paths.get(uploadDir));

                String fileName = System.currentTimeMillis() + "_" + loadImage.getOriginalFilename();
                Path filePath = Paths.get(uploadDir, fileName);

                Files.copy(
                        loadImage.getInputStream(),
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING
                );

                loadRequest.setLoadImagePath("/" + uploadDir + fileName);
            }

            LoadRequest savedRequest = loadRequestRepository.save(loadRequest);

            response.put("success", true);
            response.put("message", "Load request created successfully");
            response.put("loadRequestId", savedRequest.getId());
            response.put("customerName", savedRequest.getCustomerName());
            response.put("customerPhone", savedRequest.getCustomerPhone());

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
        }

        return response;
    }


    
    // Get Customer Load Requests
   
    
    public Map<String, Object> getLoadRequestsByCustomer(Long customerId) {

        Map<String, Object> response = new HashMap<>();

        List<LoadRequest> loadRequests =
                loadRequestRepository.findByCustomerId(customerId);

        response.put("success", true);
        response.put("count", loadRequests.size());
        response.put("loadRequests", loadRequests);

        return response;
    }
    
//get trip
    public Map<String, Object> getTripByLoadRequest(String loadRequestId) {

        Map<String, Object> response = new HashMap<>();

        List<Trip> trips = tripRepository.findAllByLoadRequestLoadRequestId(loadRequestId);

        if (trips.isEmpty()) {
            response.put("success", false);
            response.put("message", "Driver not assigned yet");
            return response;
        }

        // For simplicity, you can return the first trip's driver info
        Trip trip = trips.get(0);
        Driver driver = trip.getDriver();

        response.put("success", true);
        response.put("driverName", driver.getFullName());
        response.put("driverPhoneNumber", driver.getPhoneNumber());
        response.put("truckNumber", driver.getTruckNumber());

        String fullPath = driver.getTruckImagePath();
        String publicPath = fullPath.replace("C:/TruckAppUploads", "/uploads");
        response.put("truckImagePath", publicPath);



        return response;
    }

    // Make Payment
    public Map<String, Object> createPayment(Long tripId, Map<String, Object> paymentData) {
        Map<String, Object> response = new HashMap<>(); // ALWAYS initialize

        try {
            // Check trip exists
            Trip trip = tripRepository.findById(tripId).orElse(null);
            if (trip == null) {
                response.put("success", false);
                response.put("message", "Trip not found");
                return response; // NEVER return null
            }

            // Validate required fields
            if (!paymentData.containsKey("amount") || !paymentData.containsKey("paymentMode")) {
                response.put("success", false);
                response.put("message", "Amount and payment mode are required");
                return response;
            }

            // Create Payment
            Payment payment = new Payment();
            payment.setAmount(Double.valueOf(paymentData.get("amount").toString()));
            payment.setPaymentMode((String) paymentData.get("paymentMode"));
            payment.setPaymentStatus(paymentData.getOrDefault("paymentStatus", "PENDING").toString());
            payment.setTrip(trip); // MUST link trip

            if (paymentData.containsKey("transactionId")) {
                payment.setTransactionId((String) paymentData.get("transactionId"));
            }
            if (paymentData.containsKey("upiId")) {
                payment.setUpiId((String) paymentData.get("upiId"));
            }

            // Save payment
            Payment savedPayment = paymentRepository.save(payment);

            // Update trip
            trip.setTripStatus("COMPLETED");
            trip.setEndTime(LocalDateTime.now());
            tripRepository.save(trip);

            // Success response
            response.put("success", true);
            response.put("message", "Payment successful");
            response.put("paymentId", savedPayment.getPaymentId());
            response.put("amount", savedPayment.getAmount());

        } catch (Exception e) {
            e.printStackTrace(); // Log exact reason
            response.put("success", false);
            response.put("message", "Payment failed: " + e.getMessage());
        }

        return response; // NEVER null
    }
    ////matchindg driver
//    public Map<String, Object> findMatchingDrivers(
//            String pickupLocation,
//            String dropLocation,
//            String loadType,
//            Double weight
//    ) {
//        Map<String, Object> response = new HashMap<>();
//
//        List<Driver> drivers = driverRepository
//                .findByLoadTypeAndTruckCapacity(loadType, weight);
//
//        response.put("success", true);
//        response.put("drivers", drivers);
//        return response;
//    }
    ///create loadrequestwith advanced payment
    public Map<String, Object> createLoadRequestWithAdvancePayment(
            Long customerId,
            Long driverId,
            String pickupLocation,
            String dropLocation,
            String loadType,
            Double weight,
            Double totalAmount,
            String paymentMode,
            MultipartFile loadImage
    ) {
        Map<String, Object> response = new HashMap<>();

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new RuntimeException("Driver not found"));

        // ✅ Create Load Request
        LoadRequest loadRequest = new LoadRequest();
        loadRequest.setLoadRequestId("LOAD-" + System.currentTimeMillis());
        loadRequest.setCustomer(customer);
        loadRequest.setDriver(driver);
        loadRequest.setPickupLocation(pickupLocation);
        loadRequest.setDropLocation(dropLocation);
        loadRequest.setLoadType(loadType);
        loadRequest.setWeight(weight);
        loadRequest.setStatus("ADVANCE_PAID");

        loadRequestRepository.save(loadRequest);

        // ✅ Advance Payment (30%)
        double advanceAmount = totalAmount * 0.30;

        Payment payment = new Payment();
        payment.setPaymentId("PAY-" + System.currentTimeMillis());
        payment.setAmount(advanceAmount);
        payment.setPaymentMode(paymentMode);
        payment.setPaymentType("ADVANCE");
        paymentRepository.save(payment);

        response.put("success", true);
        response.put("message", "Load request created & advance paid");
        response.put("loadRequestId", loadRequest.getLoadRequestId());
        response.put("advancePaid", advanceAmount);

        return response;
    }
    //make full payment
    public Map<String, Object> makeFullPayment(
            Trip trip,
            String paymentMode
    ) {
        Map<String, Object> response = new HashMap<>();

        double remaining =
                trip.getFareAmount() - trip.getFareAmount();

        Payment payment = new Payment();
        payment.setPaymentId("PAY-" + System.currentTimeMillis());
        payment.setAmount(remaining);
        payment.setPaymentMode(paymentMode);
        payment.setPaymentType("FULL");

        paymentRepository.save(payment);

        trip.setStatus("COMPLETED");
        tripRepository.save(trip);

        response.put("success", true);
        response.put("message", "Full payment completed");
        return response;
    }

	private Map<String, Object> errorResponse(String string) {
		// TODO Auto-generated method stub
		return null;
	}

	public Map<String, Object> getTripByLoadRequest1(String loadRequestId) {
		// TODO Auto-generated method stub
		return null;
	}

	public boolean processTripPayment(Long numericTripId, Payment paymentRequest) {
		// TODO Auto-generated method stub
		return false;
	}


	public Customer register(Customer customer) {
		// TODO Auto-generated method stub
		return null;
	}


	public Object makeFullPayment(Long tripId, Map<String, Object> body) {
		// TODO Auto-generated method stub
		return null;
	}
}
