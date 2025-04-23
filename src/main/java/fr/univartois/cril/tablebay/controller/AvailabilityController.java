package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.dto.AvailabilityDTO;
import fr.univartois.cril.tablebay.model.slots.Availability;
import fr.univartois.cril.tablebay.model.slots.WeekAvailability;
import fr.univartois.cril.tablebay.model.teacher.Teacher;
import fr.univartois.cril.tablebay.repository.TeacherRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/availability")
public class AvailabilityController {

    private final TeacherRepository teacherRepository;

    public AvailabilityController(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    @GetMapping("/{teacherId}")
    public ResponseEntity<AvailabilityDTO> getAvailability(@PathVariable Long teacherId) {
        return teacherRepository.findById(teacherId)
                .map(teacher -> {
                    Map<String, Availability> map = new HashMap<>();
                    WeekAvailability week = teacher.getAvailability();
                    for (DayOfWeek day : DayOfWeek.values()) {
                        var dayAvailability = week.get(day);
                        map.put(day + "_MORNING", dayAvailability.getAvailability(0));
                        map.put(day + "_AFTERNOON", dayAvailability.getAvailability(1));
                    }
                    return ResponseEntity.ok(new AvailabilityDTO(map));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{teacherId}")
    public ResponseEntity<Void> setAvailability(@PathVariable Long teacherId, @RequestBody AvailabilityDTO dto) {
        var optionalTeacher = teacherRepository.findById(teacherId);
        if (optionalTeacher.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Teacher teacher = optionalTeacher.get();
        WeekAvailability week = teacher.getAvailability();

        dto.getAvailabilities().forEach((slot, value) -> {
            String[] parts = slot.split("_");
            DayOfWeek day = DayOfWeek.valueOf(parts[0]);
            int index = parts[1].equals("MORNING") ? 0 : 1;
            week.get(day).setAvailability(index, value);
        });

        return ResponseEntity.ok().build();
    }

    
}
