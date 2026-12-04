# RoomDesk

Small meeting room booking app (Spring Boot 4.2, H2 file database).

- Requirements: JDK 25, Maven 3.9+
- Build and test: `mvn verify`
- Run: `mvn spring-boot:run`, then open http://localhost:8080
- API: `GET /api/rooms`, `GET /api/reservations`, `POST /api/reservations`
- Three rooms are created on first start (empty database); data is kept in `data/roomdesk.mv.db` (git-ignored). Delete `data/` to start fresh.
