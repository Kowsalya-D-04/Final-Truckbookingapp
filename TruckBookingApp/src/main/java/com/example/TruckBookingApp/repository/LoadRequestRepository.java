package com.example.TruckBookingApp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.TruckBookingApp.model.Driver;
import com.example.TruckBookingApp.model.DriverLoadRequest;
import com.example.TruckBookingApp.model.LoadRequest;
import java.util.List;
import java.util.Optional;


@Repository
public interface LoadRequestRepository extends JpaRepository<LoadRequest, String> {

    List<LoadRequest> findByStatus(String status);

    @Query("SELECT lr FROM LoadRequest lr WHERE lr.status = 'PENDING'")
    List<LoadRequest> findPendingRequests();

    List<LoadRequest> findByCustomerId(Long customerId);

    long countByStatus(String string);

    Optional<LoadRequest> findByLoadRequestId(String loadRequestId);

	DriverLoadRequest save(DriverLoadRequest loadRequest);

    // REMOVE these lines:
    // DriverLoadRequest save(DriverLoadRequest request);
    // List<DriverLoadRequest> findByDriverId(Long id);
}


