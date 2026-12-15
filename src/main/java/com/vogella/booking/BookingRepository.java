package com.vogella.booking;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    long countByCourseId(Long courseId);

    List<Booking> findByCourseIdOrderByBookedAt(Long courseId);

    boolean existsByCourseIdAndEmailIgnoreCase(Long courseId, String email);
}
