package com.example.TruckBookingApp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.TruckBookingApp.model.Customer;
import com.example.TruckBookingApp.model.Driver;
import com.example.TruckBookingApp.model.LoadRequest;
import com.example.TruckBookingApp.model.Trip;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {

	// TripRepository.java
	List<Trip> findAllByLoadRequestLoadRequestId(String loadRequestId);


    Optional<Trip> findByTripId(String tripId);

    List<Trip> findByStatus(String status);

    List<Trip> findByDriver_Id(Integer driverId);

    @Query("SELECT t FROM Trip t WHERE t.driver.id = :driverId AND t.status = :status")
    List<Trip> findByDriverIdAndStatus(@Param("driverId") Long driverId, @Param("status") String status);

    @Query("SELECT t FROM Trip t WHERE t.status = 'IN_PROGRESS' OR t.status = 'ASSIGNED'")
    List<Trip> findActiveTrips();

    List<Trip> findByDriver_IdAndStatus(Long driverId, String status);

    @Query("SELECT COUNT(t) FROM Trip t WHERE t.status = :status")
    Long countByStatus(@Param("status") String status);

    @Query("SELECT t FROM Trip t WHERE t.driver.id = :driverId ORDER BY t.startTime DESC")
    List<Trip> findDriverTrips(@Param("driverId") Long driverId);

    List<Trip> findByDriver_Id(Long driverId);

    List<Trip> findByDriverAndStatus(Driver driver, String status);

    List<Trip> findByStatusIn(List<String> statuses);

	Optional<Customer> findByLoadRequestLoadRequestId(LoadRequest loadRequest);



	
}
