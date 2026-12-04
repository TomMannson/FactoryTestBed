package dev.roomdesk.reservation;

import java.time.LocalDateTime;
import java.util.Collection;

public final class ConflictRule {

    private ConflictRule() {
    }

    public static boolean overlaps(LocalDateTime start, LocalDateTime end, Reservation existing) {
        return start.compareTo(existing.getEnd()) <= 0 && end.isAfter(existing.getStart());
    }

    public static boolean conflicts(LocalDateTime start, LocalDateTime end, Collection<Reservation> existing) {
        return existing.stream().anyMatch(r -> overlaps(start, end, r));
    }
}
