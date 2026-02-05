package com.example.TruckBookingApp.repository;

import com.example.TruckBookingApp.model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<Driver, Long> {

    // Finders
    Optional<Driver> findByPhoneNumber(String phoneNumber);
    Optional<Driver> findByPhoneNumberAndPassword(String phoneNumber, String password);
    Optional<Driver> findByLicenseNumber(String licenseNumber);
    Optional<Driver> findByEmail(String email);
    Optional<Driver> findByTruckNumber(String truckNumber);
    Optional<Driver> findByRcNumber(String rcNumber);
    Optional<Driver> findByInsuranceNumber(String insuranceNumber);

    // Existence checks (used in Service for duplicate prevention)
    boolean existsByPhoneNumber(String phoneNumber);
    boolean existsByLicenseNumber(String licenseNumber);
    boolean existsByEmail(String email);
    boolean existsByTruckNumber(String truckNumber);
    boolean existsByRcNumber(String rcNumber);
    boolean existsByInsuranceNumber(String insuranceNumber);

    // Filtering
    List<Driver> findByStatus(String status);
    List<Driver> findByTruckType(String truckType);
    List<Driver> findByTruckCapacity(String truckCapacity);

    @Query("SELECT d FROM Driver d WHERE d.status = 'ACTIVE'")
    List<Driver> findActiveDrivers();

    @Query("SELECT d FROM Driver d WHERE d.status = 'ACTIVE' AND d.currentLatitude IS NOT NULL")
    List<Driver> findAvailableDriversWithLocation();

    @Query("SELECT d FROM Driver d WHERE d.status = 'ACTIVE' AND " +
           "(:truckType IS NULL OR d.truckType = :truckType) AND " +
           "(:truckCapacity IS NULL OR d.truckCapacity = :truckCapacity)")
    List<Driver> findAvailableDrivers(@Param("truckType") String truckType, 
                                      @Param("truckCapacity") String truckCapacity);
	long countByStatus(String string);

//    @Query("SELECT COUNT(d) FROM Driver d WHERE d.status = :status")
//    Long countByStatus(@Param("status") String status);
//	List<Driver> findByStatusAndNeedLoad(String string, String string2);
//	List<Driver> findByCurrentLocationContainingIgnoreCase(String location);
//	List<Driver> findDriversMatchingRoute(String fromLocation, String toLocation);
}
