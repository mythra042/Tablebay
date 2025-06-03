package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.repository.RoomRepository;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomRepository roomRepository;

    public RoomController(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @PostMapping
    @Operation(summary = "Ajouter une salle", description = "Crée une nouvelle salle avec ses caractéristiques (nom, capacité, etc.).")
    public Room createRoom(@RequestBody Room room) {
        return roomRepository.save(room);
    }

    @GetMapping
    @Operation(summary = "Lister les salles", description = "Retourne toutes les salles disponibles dans le système.")
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }
}
