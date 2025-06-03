package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.model.slots.BlockedSlot;
import fr.univartois.cril.tablebay.model.solver.ScheduledCoursePart;
import fr.univartois.cril.tablebay.model.solver.TimeTableSolver;
import fr.univartois.cril.tablebay.model.teacher.Teacher;
import fr.univartois.cril.tablebay.repository.CoursePartRepository;
import fr.univartois.cril.tablebay.repository.BlockedSlotRepository;
import fr.univartois.cril.tablebay.repository.ScheduledCoursePartRepository;
import fr.univartois.cril.tablebay.repository.RoomRepository;
import fr.univartois.cril.tablebay.repository.TeacherRepository;
import io.swagger.v3.oas.annotations.Operation;
import fr.univartois.cril.tablebay.model.solver.ScheduleViewDTO;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Comparator;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {
    private final CoursePartRepository coursePartRepository;
    private final TeacherRepository teacherRepository;
    private final RoomRepository roomRepository;
    private final ScheduledCoursePartRepository scheduledCoursePartRepository;
    private final BlockedSlotRepository BlockedSlotRepository;


    
    public ScheduleController(CoursePartRepository coursePartRepository, TeacherRepository teacherRepository, RoomRepository roomRepository, ScheduledCoursePartRepository scheduledCoursePartRepository, BlockedSlotRepository blockedSlotRepository) {
        this.coursePartRepository = coursePartRepository;
        this.teacherRepository = teacherRepository;
        this.roomRepository = roomRepository;
        this.scheduledCoursePartRepository = scheduledCoursePartRepository;
        this.BlockedSlotRepository = blockedSlotRepository;
    }
    
    @PostMapping("/generate")
    @Operation(summary = "Générer un emploi du temps (Prends du temps)", description = "Lance la génération automatique d'un emploi du temps pour la semaine active.")
    public ResponseEntity<String> generateAndStoreSchedule() {
        List<CoursePart> courseParts = coursePartRepository.findAll();
        List<Teacher> teachers = teacherRepository.findAll();
        List<Room> rooms = roomRepository.findAll();
        int maxSlotsPerWeek = 5 * TimeTableSolver.MAX_SLOT_PER_DAY;
        List<BlockedSlot> blockedSlotEntities = BlockedSlotRepository.findAll();
        List<Integer> blockedSlotIndexes = blockedSlotEntities.stream()
        .map(BlockedSlot::getSlotIndex)
        .toList();

        TimeTableSolver solver = new TimeTableSolver(courseParts, teachers, rooms, maxSlotsPerWeek, blockedSlotIndexes);
        solver.solve();

        List<ScheduledCoursePart> parts = solver.getAllScheduledParts();
        parts.forEach(ScheduledCoursePart::finalizeValues);

        scheduledCoursePartRepository.deleteAll(); // We erase older schedule version for now
        scheduledCoursePartRepository.saveAll(parts);

        return ResponseEntity.ok("Emploi du temps généré et stocké.");
    }



    @GetMapping("/view")
    @Operation(summary = "Afficher l'emploi du temps", description = "Retourne l'emploi du temps actuellement généré au format lisible.")
    public List<ScheduleViewDTO> getStoredSchedule() {
        List<Room> rooms = roomRepository.findAll();
        List<ScheduledCoursePart> parts = scheduledCoursePartRepository.findAll();
    
        return parts.stream()
            .sorted(Comparator.comparingInt(ScheduledCoursePart::getComputedSlot))
            .map(part -> {
                CoursePart cp = part.getCoursePart();
                String courseName = cp.getCourse() != null ? cp.getCourse().getName() : "Unknown";
                String type = cp.getType().name();
                String teacher = cp.getTeacher() != null ? cp.getTeacher().getName() : "?";
                String room = rooms.get(part.getComputedRoom()).getName();
                int slot = part.getComputedSlot();
                int dayIndex = slot / TimeTableSolver.MAX_SLOT_PER_DAY;
                int timeSlot = slot % TimeTableSolver.MAX_SLOT_PER_DAY;
                String time = String.format("%02d:%02d", 8 + (timeSlot / 2), (timeSlot % 2) * 30);
                DayOfWeek day = DayOfWeek.of(dayIndex + 1);
    
                // Groupe principal concerné (le plus haut niveau s'il y en a plusieurs)
                String groupName = part.getGroups().stream()
                .filter(g -> g.getParentGroup() == null)
                .map(g -> g.getName())
                .findFirst()
                .orElse("?");

                return new ScheduleViewDTO(courseName, type, teacher, room, day.name(), time, groupName);
            })
            .collect(Collectors.toList());
    }
    
    
}
