package com.vogella.booking;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    public record CourseView(Long id, String title, LocalDate startDate, int capacity, int freePlaces) {
    }

    public record BookingRequest(@NotBlank String participantName, @NotBlank @Email String email) {
    }

    public record BookingView(Long id, String participantName, String email) {
    }

    private final BookingService service;

    public CourseController(BookingService service) {
        this.service = service;
    }

    @GetMapping
    public List<CourseView> courses() {
        return service.allCourses().stream().map(this::view).toList();
    }

    @GetMapping("/{id}")
    public CourseView course(@PathVariable Long id) {
        return view(service.course(id));
    }

    @GetMapping("/{id}/bookings")
    public List<BookingView> participants(@PathVariable Long id) {
        return service.participants(id).stream().map(CourseController::view).toList();
    }

    @PostMapping("/{id}/bookings")
    public ResponseEntity<BookingView> book(@PathVariable Long id, @Valid @RequestBody BookingRequest request) {
        Booking booking = service.book(id, request.participantName(), request.email());
        return ResponseEntity.created(URI.create("/api/courses/" + id + "/bookings/" + booking.getId()))
                .body(view(booking));
    }

    private CourseView view(Course course) {
        return new CourseView(course.getId(), course.getTitle(), course.getStartDate(), course.getCapacity(),
                service.freePlaces(course));
    }

    private static BookingView view(Booking booking) {
        return new BookingView(booking.getId(), booking.getParticipantName(), booking.getEmail());
    }

    @ExceptionHandler(NoSuchElementException.class)
    ProblemDetail notFound(NoSuchElementException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({ CourseFullException.class, AlreadyBookedException.class })
    ProblemDetail conflict(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }
}
