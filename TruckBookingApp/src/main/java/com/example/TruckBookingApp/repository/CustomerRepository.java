package com.example.TruckBookingApp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.example.TruckBookingApp.model.Customer;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    Optional<Customer> findByPhoneNumber(String phoneNumber);
    Optional<Customer> findByPhoneNumberAndPassword(String phoneNumber, String password);
    Optional<Customer> findByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
    boolean existsByEmail(String email);
    
    // ✅ FIND BY STATUS
    List<Customer> findByStatus(String status);
    
    // ✅ SEARCH CUSTOMERS
    @Query("SELECT c FROM Customer c WHERE " +
           "LOWER(c.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "c.phoneNumber LIKE CONCAT('%', :query, '%')")
    List<Customer> searchCustomers(@Param("query") String query);
    
    // ✅ COUNT BY STATUS
    Long countByStatus(String status);
}