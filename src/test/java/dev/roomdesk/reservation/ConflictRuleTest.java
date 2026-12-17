package dev.roomdesk.reservation;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConflictRuleTest {

    private static final LocalDateTime NINE = LocalDateTime.of(2030, 1, 7, 9, 0);
    private static final LocalDateTime TEN = NINE.plusHours(1);
    private static final LocalDateTime ELEVEN = NINE.plusHours(2);

    private final Reservation existing = new Reservation(1L, "ann", NINE, TEN);

    @Test
    void overlappingIntervalConflicts() {
        assertThat(ConflictRule.overlaps(NINE.plusMinutes(30), ELEVEN, existing)).isTrue();
    }

    @Test
    void containedIntervalConflicts() {
        assertThat(ConflictRule.overlaps(NINE.plusMinutes(10), NINE.plusMinutes(20), existing)).isTrue();
    }

    @Test
    void intervalFarAfterDoesNotConflict() {
        assertThat(ConflictRule.overlaps(ELEVEN, ELEVEN.plusHours(1), existing)).isFalse();
    }

    @Test
    void intervalEndingWhenExistingStartsDoesNotConflict() {
        assertThat(ConflictRule.overlaps(NINE.minusHours(1), NINE, existing)).isFalse();
    }

    @Test
    void intervalStartingWhenExistingEndsDoesNotConflict() {
        assertThat(ConflictRule.overlaps(TEN, ELEVEN, existing)).isFalse();
    }

    @Test
    void identicalIntervalConflicts() {
        assertThat(ConflictRule.overlaps(NINE, TEN, existing)).isTrue();
    }

    @Test
    void intervalOverlappingEndByOneMinuteConflicts() {
        assertThat(ConflictRule.overlaps(TEN.minusMinutes(1), ELEVEN, existing)).isTrue();
    }

    @Test
    void intervalOverlappingStartByOneMinuteConflicts() {
        assertThat(ConflictRule.overlaps(NINE.minusHours(1), NINE.plusMinutes(1), existing)).isTrue();
    }

    @Test
    void conflictsChecksAllExistingReservations() {
        Reservation later = new Reservation(1L, "bob", ELEVEN, ELEVEN.plusHours(1));
        assertThat(ConflictRule.conflicts(ELEVEN.plusMinutes(5), ELEVEN.plusMinutes(30), List.of(existing, later))).isTrue();
        assertThat(ConflictRule.conflicts(TEN.plusMinutes(5), TEN.plusMinutes(30), List.of(existing, later))).isFalse();
    }
}
