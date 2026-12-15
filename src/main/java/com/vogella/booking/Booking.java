package com.vogella.booking;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** One participant's place in a course. */
@Entity
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Course course;

    private String participantName;

    private String email;

    private Instant bookedAt;

    protected Booking() {
    }

    public Booking(Course course, String participantName, String email, Instant bookedAt) {
        this.course = course;
        this.participantName = participantName;
        this.email = email;
        this.bookedAt = bookedAt;
    }

    public Long getId() {
        return id;
    }

    public Course getCourse() {
        return course;
    }

    public String getParticipantName() {
        return participantName;
    }

    public String getEmail() {
        return email;
    }

    public Instant getBookedAt() {
        return bookedAt;
    }
}
