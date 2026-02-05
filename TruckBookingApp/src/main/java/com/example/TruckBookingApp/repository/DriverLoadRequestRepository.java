package com.example.TruckBookingApp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.TruckBookingApp.model.DriverLoadRequest;
import java.util.List;

public interface DriverLoadRequestRepository extends JpaRepository<DriverLoadRequest, Long> {

    List<DriverLoadRequest> findByDriver_Id(Long driverId);
    List<DriverLoadRequest> findByDriver_IdAndStatus(Long driverId, String status);
    List<DriverLoadRequest> findByStatus(String status);
}





