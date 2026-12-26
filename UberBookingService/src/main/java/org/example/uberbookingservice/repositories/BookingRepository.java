package org.example.uberbookingservice.repositories;

import jakarta.transaction.Transactional;
import org.example.uberprojectentityservice.models.Booking;
import org.example.uberprojectentityservice.models.BookingStatus;
import org.example.uberprojectentityservice.models.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Modifying
    @Transactional // to warp update and delete query in a transaction
    // Updates the booking only if it still has the expected status.
    // Returns the number of rows changed: 1 = updated, 0 = someone else changed it first.
    @Query("UPDATE Booking b SET b.bookingStatus = :newStatus, b.driver = :driver WHERE b.id = :id AND b.bookingStatus = :expectedStatus")
    int assignDriverIfStatusIs(@Param("id") Long id, @Param("expectedStatus") BookingStatus expectedStatus, @Param("newStatus") BookingStatus newStatus, @Param("driver") Driver driver);

}
