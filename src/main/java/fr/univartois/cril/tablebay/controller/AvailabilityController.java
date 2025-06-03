package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.dto.AvailabilityDTO;
import fr.univartois.cril.tablebay.dto.AvailabilityViewDTO;
import fr.univartois.cril.tablebay.model.slots.Availability;
import fr.univartois.cril.tablebay.model.slots.WeekAvailability;
import fr.univartois.cril.tablebay.model.teacher.Teacher;
import fr.univartois.cril.tablebay.repository.TeacherRepository;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/availability")
public class AvailabilityController {

    private final TeacherRepository teacherRepository;

    private static final int MAX_SLOT_PER_DAY = 8;

    public AvailabilityController(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    @GetMapping("/{teacherId}")
    @Operation(summary = "Consulter la disponibilité brute", description = "Retourne les disponibilités de l’enseignant sous forme brute (codes).")
    public ResponseEntity<AvailabilityDTO> getAvailability(@PathVariable Long teacherId) {
        Teacher teacher = teacherRepository.findById(teacherId).orElse(null);
        if (teacher == null) {
            return ResponseEntity.notFound().build();
        }

        Map<Integer, Availability> map = new HashMap<>();
        WeekAvailability week = teacher.getAvailability();

        for (DayOfWeek day : DayOfWeek.values()) {
            for (int i = 0; i < MAX_SLOT_PER_DAY; i++) {
                int globalSlot = (day.getValue() - 1) * MAX_SLOT_PER_DAY + i;
                map.put(globalSlot, week.get(day).getAvailability(i));
            }
        }

        return ResponseEntity.ok(new AvailabilityDTO(map));
    }

    @PutMapping("/{teacherId}")
    @Operation(summary = "Mettre à jour la disponibilité", description = "Modifie les créneaux de disponibilité d’un enseignant.")
    public ResponseEntity<Void> updateAvailability(@PathVariable Long teacherId, @RequestBody AvailabilityDTO dto) {
        Teacher teacher = teacherRepository.findById(teacherId).orElse(null);
        if (teacher == null) {
            return ResponseEntity.notFound().build();
        }

        WeekAvailability week = teacher.getAvailability();

        dto.getAvailabilities().forEach((slotIndex, availability) -> {
            int dayIndex = slotIndex / MAX_SLOT_PER_DAY;
            int indexInDay = slotIndex % MAX_SLOT_PER_DAY;
            DayOfWeek day = DayOfWeek.of(dayIndex + 1);
            week.get(day).setAvailability(indexInDay, availability);
        });

        teacherRepository.save(teacher);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{teacherId}/readable")
    @Operation(summary = "Consulter la disponibilité lisible", description = "Retourne la disponibilité de l’enseignant au format compréhensible.")
    public ResponseEntity<List<AvailabilityViewDTO>> getAvailabilityReadable(@PathVariable Long teacherId) {
        Teacher teacher = teacherRepository.findById(teacherId).orElse(null);
        if (teacher == null) {
            return ResponseEntity.notFound().build();
        }

        WeekAvailability week = teacher.getAvailability();
        List<AvailabilityViewDTO> result = new java.util.ArrayList<>();

        for (DayOfWeek day : DayOfWeek.values()) {
            for (int i = 0; i < MAX_SLOT_PER_DAY; i++) {
                int slotIndex = (day.getValue() - 1) * MAX_SLOT_PER_DAY + i;
                Availability availability = week.get(day).getAvailability(i);

                int hour = 8 + (i / 2);
                int minute = (i % 2) * 30;
                String time = String.format("%02d:%02d", hour, minute);

                result.add(new AvailabilityViewDTO(slotIndex, day.name(), time, availability));
            }
        }

        return ResponseEntity.ok(result);
    }

}
