package dev.roomdesk.reservation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record ReservationRequest(
        @NotNull Long roomId,
        @NotBlank String person,
        @NotNull LocalDateTime start,
        @NotNull LocalDateTime end,
        String comment) {
}
