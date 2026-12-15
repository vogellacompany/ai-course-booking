package com.vogella.booking;

public class CourseFullException extends RuntimeException {

    public CourseFullException(Course course) {
        super("The course " + course.getTitle() + " is fully booked");
    }
}
