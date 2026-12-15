package com.vogella.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class BookingServiceTest {

    @Autowired
    CourseRepository courses;

    @Autowired
    BookingRepository bookings;

    BookingService service;

    Course course;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-01T09:00:00Z"), ZoneOffset.UTC);
        service = new BookingService(courses, bookings, clock);
        course = courses.save(new Course("Test course", LocalDate.of(2027, 1, 11), 2));
    }

    @Test
    void shouldReduceFreePlacesWithEachBooking() {
        service.book(course.getId(), "Ada", "ada@example.com");

        assertThat(service.freePlaces(course)).isEqualTo(1);
    }

    @Test
    void shouldRejectABookingWhenTheCourseIsFull() {
        service.book(course.getId(), "Ada", "ada@example.com");
        service.book(course.getId(), "Alan", "alan@example.com");

        assertThatThrownBy(() -> service.book(course.getId(), "Grace", "grace@example.com"))
                .isInstanceOf(CourseFullException.class);
    }

    @Test
    void shouldRejectTheSameEmailTwiceIgnoringCase() {
        service.book(course.getId(), "Ada", "ada@example.com");

        assertThatThrownBy(() -> service.book(course.getId(), "Ada", "ADA@example.com"))
                .isInstanceOf(AlreadyBookedException.class);
    }
}
