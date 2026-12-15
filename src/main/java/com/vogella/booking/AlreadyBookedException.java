package com.vogella.booking;

public class AlreadyBookedException extends RuntimeException {

    public AlreadyBookedException(String email) {
        super(email + " has already booked this course");
    }
}
