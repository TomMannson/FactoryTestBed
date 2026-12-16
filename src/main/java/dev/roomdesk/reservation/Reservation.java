package dev.roomdesk.reservation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

@Entity
public class Reservation {

    public static final int MAX_COMMENT_LENGTH = 200;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long roomId;
    private String person;
    @Column(name = "start_time")
    private LocalDateTime start;
    @Column(name = "end_time")
    private LocalDateTime end;

    @Column(length = MAX_COMMENT_LENGTH)
    private String comment;

    protected Reservation() {
    }

    public Reservation(Long roomId, String person, LocalDateTime start, LocalDateTime end) {
        this(roomId, person, start, end, null);
    }

    public Reservation(Long roomId, String person, LocalDateTime start, LocalDateTime end, String comment) {
        this.roomId = roomId;
        this.person = person;
        this.start = start;
        this.end = end;
        this.comment = comment;
    }

    public Long getId() {
        return id;
    }

    public Long getRoomId() {
        return roomId;
    }

    public String getPerson() {
        return person;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public String getComment() {
        return comment;
    }
}
