package dev.roomdesk.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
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

    private static final String TOO_LONG = "comment must be at most 200 characters";
    private static final String BLANK = "comment must not be blank";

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
    void storesCommentAndReturnsItInList() {
        assertCreatedWithComment("2030-02-01", "projector needed");

        Map<?, ?>[] all = http.getForEntity("/api/reservations", Map[].class).getBody();
        assertThat(Arrays.stream(all).map(r -> (Object) r.get("comment"))).contains("projector needed");
    }

    @Test
    void commentMayBeOmitted() {
        ResponseEntity<Map> response = post(body("2030-02-02T09:00:00", "2030-02-02T10:00:00"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().containsKey("comment")).isTrue();
        assertThat(response.getBody().get("comment")).isNull();
    }

    @Test
    void commentMayBeNull() {
        assertCreatedWithComment("2030-02-03", null);
    }

    @Test
    void acceptsCommentOfMaximumLength() {
        assertCreatedWithComment("2030-02-04", "a".repeat(200));
    }

    @Test
    void acceptsMultilineComment() {
        assertCreatedWithComment("2030-02-05", "\nfirst line\nsecond line\n");
    }

    @Test
    void rejectsTooLongComment() {
        assertRejected("2030-02-06", "a".repeat(201), TOO_LONG);
    }

    @Test
    void rejectsEmptyComment() {
        assertRejected("2030-02-07", "", BLANK);
    }

    @Test
    void rejectsWhitespaceOnlyComment() {
        assertRejected("2030-02-08", "   \n\t", BLANK);
    }

    private void assertCreatedWithComment(String day, String comment) {
        ResponseEntity<Map> response = post(bodyWithComment(day, comment));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody().get("comment")).isEqualTo(comment);
    }

    private void assertRejected(String day, String comment, String message) {
        ResponseEntity<Map> response = post(bodyWithComment(day, comment));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().get("error")).isEqualTo(message);
    }

    private ResponseEntity<Map> post(Map<String, Object> body) {
        return http.postForEntity("/api/reservations", body, Map.class);
    }

    private static Map<String, Object> bodyWithComment(String day, String comment) {
        Map<String, Object> body = new HashMap<>(body(day + "T09:00:00", day + "T10:00:00"));
        body.put("comment", comment);
        return body;
    }

    private static Map<String, Object> body(String start, String end) {
        return Map.of("roomId", 1, "person", "ann", "start", start, "end", end);
    }
}
