package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.dto.CoursePartAvailabilityDTO;
import fr.univartois.cril.tablebay.dto.CoursePartAvailabilityViewDTO;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.repository.CoursePartRepository;
import fr.univartois.cril.tablebay.repository.RoomRepository;
import fr.univartois.cril.tablebay.service.WeekValidator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/course-parts")
public class CoursePartController {

    private final CoursePartRepository coursePartRepository;
    private final RoomRepository roomRepository;

    @Autowired
    private WeekValidator weekValidator;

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

    @GetMapping("/{id}/rooms")
    public ResponseEntity<List<Room>> getCompatibleRooms(@PathVariable Long id) {
        return coursePartRepository.findById(id)
                .map(cp -> ResponseEntity.ok(cp.getCompatibleRooms()))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/rooms")
    public ResponseEntity<Void> updateCompatibleRooms(@PathVariable Long id, @RequestBody List<Long> roomIds) {
        Optional<CoursePart> optionalCp = coursePartRepository.findById(id);
        if (!optionalCp.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        CoursePart cp = optionalCp.get();
        weekValidator.checkNotLocked(cp.getWeek());

        List<Room> rooms = roomRepository.findAllById(roomIds);
        cp.setCompatibleRooms(rooms);
        coursePartRepository.save(cp);

        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/availability")
    public ResponseEntity<Void> updateAvailability(@PathVariable Long id, @RequestBody CoursePartAvailabilityDTO dto) {
        var cpOptional = coursePartRepository.findById(id);
        if (cpOptional.isEmpty()) return ResponseEntity.notFound().build();

        CoursePart cp = cpOptional.get();
        weekValidator.checkNotLocked(cp.getWeek());

        var availability = cp.getAvailability();
        int maxSlotPerDay = 20;
        dto.getAvailabilities().forEach((slotIndex, value) -> {
            int dayIndex = slotIndex / maxSlotPerDay;
            int indexInDay = slotIndex % maxSlotPerDay;
            availability.get(java.time.DayOfWeek.of(dayIndex + 1)).setAvailability(indexInDay, value);
        });

        coursePartRepository.save(cp);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/availability/readable")
    public ResponseEntity<List<CoursePartAvailabilityViewDTO>> getReadableAvailability(@PathVariable Long id) {
        var cpOptional = coursePartRepository.findById(id);
        if (cpOptional.isEmpty()) return ResponseEntity.notFound().build();

        CoursePart cp = cpOptional.get();
        List<CoursePartAvailabilityViewDTO> result = new ArrayList<>();

        int maxSlotPerDay = 20;

        for (var day : java.time.DayOfWeek.values()) {
            var dayAvail = cp.getAvailability().get(day);
            for (int i = 0; i < dayAvail.getAvailabilitySize(); i++) {
                int slotIndex = (day.getValue() - 1) * maxSlotPerDay + i;
                int hour = 8 + (i / 2);
                int minute = (i % 2) * 30;
                String time = String.format("%02d:%02d", hour, minute);

                result.add(new CoursePartAvailabilityViewDTO(
                    slotIndex,
                    day.name(),
                    time,
                    dayAvail.getAvailability(i)
                ));
            }
        }

        return ResponseEntity.ok(result);
    }
}
