package dev.roomdesk.room;

import java.util.List;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class RoomSeed {

    @Bean
    ApplicationRunner seedRooms(RoomRepository rooms) {
        return args -> {
            if (rooms.count() == 0) {
                rooms.saveAll(List.of(new Room("Alpha", 4), new Room("Bravo", 8), new Room("Charlie", 20)));
            }
        };
    }
}
