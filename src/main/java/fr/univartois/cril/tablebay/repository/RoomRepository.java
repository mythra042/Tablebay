package fr.univartois.cril.tablebay.repository;

import fr.univartois.cril.tablebay.model.room.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {
}
