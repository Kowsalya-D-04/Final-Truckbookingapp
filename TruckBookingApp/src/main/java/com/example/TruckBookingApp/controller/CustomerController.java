package com.example.TruckBookingApp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.TruckBookingApp.model.Customer;
import com.example.TruckBookingApp.model.LoadRequest;
import com.example.TruckBookingApp.model.Payment;
import com.example.TruckBookingApp.model.Trip;
import com.example.TruckBookingApp.repository.CustomerRepository;
import com.example.TruckBookingApp.repository.PaymentRepository;
import com.example.TruckBookingApp.repository.TripRepository;
import com.example.TruckBookingApp.service.CustomerService;

import java.awt.PageAttributes.MediaType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/customer")
@CrossOrigin(origins = "*")
public class CustomerController {
    
    @Autowired
    private CustomerService customerService;
    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private PaymentRepository paymentRepository;
    @Autowired
    private CustomerRepository customerRepository;

//Register
    @PostMapping("/register")
    public ResponseEntity<?> registerCustomer(@RequestBody Customer customer) {

        if (customer.getPhoneNumber() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Phone number is required"));
        }

        Customer savedCustomer = customerRepository.save(customer);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Customer registered successfully",
                "customerId", savedCustomer.getId()
        ));
    }
   
    
        // ================= LOGIN =================
        @PostMapping("/login")
        public ResponseEntity<Map<String, Object>> loginCustomer(
                @RequestBody Map<String, String> credentials) {

            String phone = credentials.get("phoneNumber");
            String password = credentials.get("password");

            Map<String, Object> response = customerService.loginCustomer(phone, password);
            return getResponseEntity(response);
        }

        // ================= CREATE LOAD REQUEST =================
        @PostMapping(
        	    value = "/{customerId}/load-request",
        	    consumes = "multipart/form-data"
        	)
       
        public ResponseEntity<Map<String, Object>> createLoadRequest(
                @RequestParam String phoneNumber,
                @RequestParam String customerName,   // 👈 ADD

                @RequestParam String pickupLocation,
                @RequestParam String dropLocation,
                @RequestParam String loadType,
                @RequestParam Double weight,

                @RequestParam(required = false) Double latitude,
                @RequestParam(required = false) Double longitude,
                @RequestParam(required = false) MultipartFile loadImage
        ) {
            return ResponseEntity.ok(
                    customerService.createLoadRequestWithImage(
                            phoneNumber,
                            customerName,
                            pickupLocation,
                            dropLocation,
                            loadType,
                            weight,
                            latitude,
                            longitude,
                            loadImage
                    )
            );
        }


        // ================= GET LOAD REQUESTS =================


        


        public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
        }


     // ================= GET LOAD REQUESTS BY CUSTOMER =================
      

           @GetMapping("/{customerId}/load-requests")
            public Map<String, Object> getLoadRequests(
                    @PathVariable Long customerId) {

                return customerService.getLoadRequestsByCustomer(customerId);
            }
        

        
        
        

        // ================= GET TRIP DETAILS =================
        @GetMapping("/load-request/{loadRequestId}/trip")
        public ResponseEntity<Map<String, Object>> getTripDetails(
                @PathVariable String loadRequestId) {

            Map<String, Object> response =
                    customerService.getTripByLoadRequest(loadRequestId);

            System.out.println("Truck image path = " + response.get("truckImagePath"));

            return getResponseEntity(response);
        }
        @PutMapping("/admin/customers/{id}")
        public Customer updateCustomer(@PathVariable Long id,
                                       @RequestBody Customer customer) {
            customer.setId(id);
            return customerRepository.save(customer);
        }

        @DeleteMapping("/admin/customers/{id}")
        public void deleteCustomer(@PathVariable Long id) {
            customerRepository.deleteById(id);
        }


        @PostMapping("/trip/{tripId}/payment")
        public ResponseEntity<?> makePayment(
                @PathVariable String tripId,
                @RequestBody Map<String, Object> paymentRequest) {

            if (!tripId.startsWith("TRIP-")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Invalid trip ID format"));
            }

            Long numericTripId;
            try {
                numericTripId = Long.parseLong(tripId.replace("TRIP-", ""));
            } catch (NumberFormatException e) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Trip ID must be numeric"));
            }

            Trip trip = tripRepository.findById(numericTripId)
                    .orElseThrow();

            if (trip.getPayment() != null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Payment already done"));
            }

            Object amountObj = paymentRequest.get("amount");
            Object paymentModeObj = paymentRequest.get("paymentMode");

            if (amountObj == null || paymentModeObj == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Amount and paymentMode are required"));
            }

            Double amount;
            try {
                amount = Double.parseDouble(amountObj.toString());
            } catch (NumberFormatException e) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Invalid amount"));
            }

            Payment payment = new Payment();
            payment.setAmount(amount);
            payment.setPaymentMode(paymentModeObj.toString());
            payment.setPaymentId("PAY-" + System.currentTimeMillis());

            paymentRepository.save(payment);

            trip.setPayment(payment);
            tripRepository.save(trip);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Payment successful",
                    "tripId", tripId,
                    "paymentId", payment.getPaymentId()
            ));
        }

        
        ///load reuest+30%advanced payment
        @PostMapping(
                value = "/{customerId}/load-request/confirm",
                consumes = "multipart/form-data"
        )
        public ResponseEntity<?> createLoadRequestWithAdvance(
                @PathVariable Long customerId,
                @RequestParam Long driverId,
                @RequestParam String pickupLocation,
                @RequestParam String dropLocation,
                @RequestParam String loadType,
                @RequestParam Double weight,
                @RequestParam Double totalAmount,
                @RequestParam String paymentMode,
                @RequestParam(required = false) MultipartFile loadImage
        ) {
            return ResponseEntity.ok(
                    customerService.createLoadRequestWithAdvancePayment(
                            customerId,
                            driverId,
                            pickupLocation,
                            dropLocation,
                            loadType,
                            weight,
                            totalAmount,
                            paymentMode,
                            loadImage
                    )
            );
        }
    
     // ================= VIEW MATCHING DRIVERS =================
//        @GetMapping("/drivers/match")
//        public ResponseEntity<?> getMatchingDrivers(
//                @RequestParam String pickupLocation,
//                @RequestParam String dropLocation,
//                @RequestParam String loadType,
//                @RequestParam Double weight
//        ) {
//            return ResponseEntity.ok(
//                    customerService.findMatchingDrivers(
//                            pickupLocation,
//                            dropLocation,
//                            loadType,
//                            weight
//                    )
//            );
//        }

        // ================= COMMON RESPONSE HANDLER =================
        private ResponseEntity<Map<String, Object>> getResponseEntity(
                Map<String, Object> response) {

            if (response == null) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of(
                                "success", false,
                                "message", "Server error: response is null"
                        ));
            }

            Boolean success = Boolean.TRUE.equals(response.get("success"));

            if (success) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(response);
            }
        }
    }
