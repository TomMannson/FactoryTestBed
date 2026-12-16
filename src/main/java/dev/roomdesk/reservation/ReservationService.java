package dev.roomdesk.reservation;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ReservationService {

    private final ReservationRepository reservations;

    public ReservationService(ReservationRepository reservations) {
        this.reservations = reservations;
    }

    public List<Reservation> findAll() {
        return reservations.findAll();
    }

    public Reservation create(ReservationRequest request) {
        if (!request.end().isAfter(request.start())) {
            throw new InvalidReservationException("end must be after start");
        }
        validateComment(request.comment());
        if (ConflictRule.conflicts(request.start(), request.end(), reservations.findByRoomId(request.roomId()))) {
            throw new ReservationConflictException("room is already reserved in that time");
        }
        return reservations.save(new Reservation(request.roomId(), request.person(), request.start(), request.end(), request.comment()));
    }

    private static void validateComment(String comment) {
        if (comment == null) {
            return;
        }
        if (comment.isBlank()) {
            throw new InvalidReservationException("comment must not be blank");
        }
        if (comment.length() > Reservation.MAX_COMMENT_LENGTH) {
            throw new InvalidReservationException(
                    "comment must be at most " + Reservation.MAX_COMMENT_LENGTH + " characters");
        }
    }
}
