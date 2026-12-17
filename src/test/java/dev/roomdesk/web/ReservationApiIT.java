package dev.roomdesk.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    void acceptsMissingOrNullComment() {
        ResponseEntity<String> missing = post(body("2030-02-01T09:00:00", "2030-02-01T10:00:00"));
        assertThat(missing.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(missing.getBody()).contains("\"comment\":null");

        ResponseEntity<String> explicitNull = post(bodyWithComment("2030-02-02", null));
        assertThat(explicitNull.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(explicitNull.getBody()).contains("\"comment\":null");
    }

    @Test
    void savesCommentUnchangedAndReturnsIt() {
        ResponseEntity<String> created = post(bodyWithComment("2030-02-03", "  bring the projector  "));
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody()).contains("\"comment\":\"  bring the projector  \"");
        assertThat(http.getForEntity("/api/reservations", String.class).getBody())
                .contains("\"comment\":\"  bring the projector  \"");
    }

    @Test
    void acceptsCommentOfMaximumLength() {
        String comment = "a".repeat(200);
        ResponseEntity<String> created = post(bodyWithComment("2030-02-04", comment));
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody()).contains(comment);
    }

    @Test
    void rejectsTooLongCommentWithoutCreatingReservation() {
        ResponseEntity<String> rejected = post(bodyWithComment("2030-02-05", "a".repeat(201)));
        assertThat(rejected.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(rejected.getBody()).isEqualTo("{\"error\":\"comment must be at most 200 characters\"}");

        assertThat(post(bodyWithComment("2030-02-05", "ok")).getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t\n"})
    void rejectsBlankComment(String comment) {
        ResponseEntity<String> rejected = post(bodyWithComment("2030-02-06", comment));
        assertThat(rejected.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(rejected.getBody()).isEqualTo("{\"error\":\"comment must not be blank\"}");
    }

    private ResponseEntity<String> post(Map<String, Object> body) {
        return http.postForEntity("/api/reservations", body, String.class);
    }

    private static Map<String, Object> body(String start, String end) {
        return Map.of("roomId", 1, "person", "ann", "start", start, "end", end);
    }

    private static Map<String, Object> bodyWithComment(String day, String comment) {
        Map<String, Object> body = new HashMap<>(body(day + "T09:00:00", day + "T10:00:00"));
        body.put("comment", comment);
        return body;
    }
}
