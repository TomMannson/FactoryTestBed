package dev.roomdesk.reservation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public record ReservationRequest(
        @NotNull Long roomId,
        @NotBlank String person,
        @NotNull LocalDateTime start,
        @NotNull LocalDateTime end,
        @Size(max = 200, message = "must be at most 200 characters")
        @Pattern(regexp = "(?sU)\\s*\\S.*", message = "must not be blank")
        String comment) {
}
