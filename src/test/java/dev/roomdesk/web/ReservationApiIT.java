package dev.roomdesk.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@AutoConfigureTestRestTemplate
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"logging.level.root=WARN", "spring.main.banner-mode=off"})
class ReservationApiIT {

    @Autowired
    private TestRestTemplate http;

    @Test
    void createsReservationAndRejectsOverlapWithConflict() throws Exception {
        Path scratch = Files.createTempDirectory("roomdesk-it");
        Files.writeString(scratch.resolve("probe.txt"), "ok");

        Map<String, Object> first = body("2030-01-07T09:00:00", "2030-01-07T10:00:00");
        assertThat(http.postForEntity("/api/reservations", first, String.class).getStatusCode()).isEqualTo(HttpStatus.CREATED);

        Map<String, Object> overlapping = body("2030-01-07T09:30:00", "2030-01-07T10:30:00");
        assertThat(http.postForEntity("/api/reservations", overlapping, String.class).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        assertThat(http.getForEntity("/api/rooms", String.class).getBody()).contains("Alpha", "Bravo", "Charlie");
    }

    @Test
    void storesCommentOfMaximumLength() {
        String comment = "x".repeat(200);

        var created = http.postForEntity("/api/reservations", withComment("2030-02-01", comment), String.class);

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody()).contains(comment);
        assertThat(http.getForEntity("/api/reservations", String.class).getBody()).contains(comment);
    }

    @Test
    void acceptsMissingOrNullComment() {
        var missing = body("2030-02-02T09:00:00", "2030-02-02T10:00:00");
        assertThat(http.postForEntity("/api/reservations", missing, String.class).getStatusCode()).isEqualTo(HttpStatus.CREATED);

        var explicitNull = withComment("2030-02-03", null);
        assertThat(http.postForEntity("/api/reservations", explicitNull, String.class).getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    @Test
    void rejectsTooLongComment() {
        var response = http.postForEntity("/api/reservations", withComment("2030-02-04", "x".repeat(201)), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).contains("comment must be at most 200 characters");
    }

    @Test
    void rejectsEmptyOrBlankComment() {
        for (String comment : new String[] {"", "   ", "\t\n"}) {
            var response = http.postForEntity("/api/reservations", withComment("2030-02-05", comment), String.class);

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
            assertThat(response.getBody()).contains("comment must not be blank");
        }
    }

    private static Map<String, Object> withComment(String day, String comment) {
        Map<String, Object> body = new HashMap<>(body(day + "T09:00:00", day + "T10:00:00"));
        body.put("comment", comment);
        return body;
    }

    private static Map<String, Object> body(String start, String end) {
        return Map.of("roomId", 1, "person", "ann", "start", start, "end", end);
    }
}
