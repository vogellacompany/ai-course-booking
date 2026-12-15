package com.vogella.booking;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CourseControllerTest {

    @Autowired
    MockMvcTester mvc;

    @Test
    void shouldListTheCoursesWithTheirFreePlaces() {
        assertThat(mvc.get().uri("/api/courses"))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].freePlaces").isEqualTo(12);
    }

    @Test
    void shouldCreateABooking() {
        assertThat(book(1, "{\"participantName\":\"Ada\",\"email\":\"ada@example.com\"}"))
                .hasStatus(201);
        assertThat(mvc.get().uri("/api/courses/1"))
                .bodyJson().extractingPath("$.freePlaces").isEqualTo(11);
    }

    @Test
    void shouldAnswerConflictWhenTheCourseIsFull() {
        book(3, "{\"participantName\":\"Ada\",\"email\":\"ada@example.com\"}");
        book(3, "{\"participantName\":\"Alan\",\"email\":\"alan@example.com\"}");

        assertThat(book(3, "{\"participantName\":\"Grace\",\"email\":\"grace@example.com\"}"))
                .hasStatus(409);
    }

    @Test
    void shouldRejectAnInvalidEmail() {
        assertThat(book(1, "{\"participantName\":\"Ada\",\"email\":\"not-an-email\"}"))
                .hasStatus(400);
    }

    @Test
    void shouldAnswerNotFoundForAnUnknownCourse() {
        assertThat(mvc.get().uri("/api/courses/99")).hasStatus(404);
    }

    private org.springframework.test.web.servlet.assertj.MvcTestResult book(int courseId, String json) {
        return mvc.post().uri("/api/courses/{id}/bookings", courseId)
                .contentType(MediaType.APPLICATION_JSON).content(json).exchange();
    }
}
