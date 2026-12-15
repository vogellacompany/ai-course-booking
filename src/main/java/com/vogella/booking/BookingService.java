package com.vogella.booking;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final CourseRepository courses;
    private final BookingRepository bookings;
    private final Clock clock;

    public BookingService(CourseRepository courses, BookingRepository bookings, Clock clock) {
        this.courses = courses;
        this.bookings = bookings;
        this.clock = clock;
    }

    public List<Course> allCourses() {
        return courses.findAll();
    }

    public Course course(Long courseId) {
        return courses.findById(courseId)
                .orElseThrow(() -> new NoSuchElementException("Unknown course " + courseId));
    }

    public int freePlaces(Course course) {
        return course.getCapacity() - (int) bookings.countByCourseId(course.getId());
    }

    @Transactional
    public Booking book(Long courseId, String participantName, String email) {
        Course course = course(courseId);
        if (bookings.existsByCourseIdAndEmailIgnoreCase(courseId, email)) {
            throw new AlreadyBookedException(email);
        }
        if (freePlaces(course) <= 0) {
            throw new CourseFullException(course);
        }
        return bookings.save(new Booking(course, participantName, email, Instant.now(clock)));
    }

    public List<Booking> participants(Long courseId) {
        course(courseId);
        return bookings.findByCourseIdOrderByBookedAt(courseId);
    }
}
