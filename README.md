# RoomDesk

Small meeting room booking app (Spring Boot, H2 in memory).

- Requirements: JDK 21, Maven 3.9+
- Build and test: `mvn verify`
- Run: `mvn spring-boot:run`, then open http://localhost:8080
- API: `GET /api/rooms`, `GET /api/reservations`, `POST /api/reservations`
- Three rooms are created at startup; data is lost on restart.
