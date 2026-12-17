package dev.roomdesk.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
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
    void allowsBackToBackReservationsInEitherOrder() {
        assertThat(post("2030-02-04T09:00:00", "2030-02-04T10:00:00")).isEqualTo(HttpStatus.CREATED);
        assertThat(post("2030-02-04T10:00:00", "2030-02-04T11:00:00")).isEqualTo(HttpStatus.CREATED);

        assertThat(post("2030-02-05T10:00:00", "2030-02-05T11:00:00")).isEqualTo(HttpStatus.CREATED);
        assertThat(post("2030-02-05T09:00:00", "2030-02-05T10:00:00")).isEqualTo(HttpStatus.CREATED);

        assertThat(post("2030-02-04T09:59:00", "2030-02-04T10:30:00")).isEqualTo(HttpStatus.CONFLICT);
    }

    private HttpStatusCode post(String start, String end) {
        return http.postForEntity("/api/reservations", body(start, end), String.class).getStatusCode();
    }

    private static Map<String, Object> body(String start, String end) {
        return Map.of("roomId", 1, "person", "ann", "start", start, "end", end);
    }
}
