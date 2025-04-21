package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.repository.CoursePartRepository;
import fr.univartois.cril.tablebay.repository.RoomRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/course-parts")
public class CoursePartController {

    private final CoursePartRepository coursePartRepository;
    private final RoomRepository roomRepository;

    public CoursePartController(CoursePartRepository coursePartRepository, RoomRepository roomRepository) {
        this.coursePartRepository = coursePartRepository;
        this.roomRepository = roomRepository;
    }

    @PostMapping
    public CoursePart createCoursePart(@RequestBody CoursePart coursePart) {
        return coursePartRepository.save(coursePart);
    }

    @GetMapping
    public List<CoursePart> getAllCourseParts() {
        return coursePartRepository.findAll();
    }

    // 🔍 Obtenir les salles compatibles d'un CoursePart
    @GetMapping("/{id}/rooms")
    public ResponseEntity<List<Room>> getCompatibleRooms(@PathVariable Long id) {
        return coursePartRepository.findById(id)
                .map(cp -> ResponseEntity.ok(cp.getCompatibleRooms()))
                .orElse(ResponseEntity.notFound().build());
    }

    // ✍️ Mettre à jour les salles compatibles d'un CoursePart
    @PutMapping("/{id}/rooms")
    public ResponseEntity<Void> updateCompatibleRooms(@PathVariable Long id, @RequestBody List<Long> roomIds) {
        Optional<CoursePart> optionalCp = coursePartRepository.findById(id);
        if (!optionalCp.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        CoursePart cp = optionalCp.get();
        List<Room> rooms = roomRepository.findAllById(roomIds);
        cp.setCompatibleRooms(rooms);
        coursePartRepository.save(cp);

        return ResponseEntity.ok().build();
    }
}
