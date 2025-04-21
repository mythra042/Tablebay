package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.model.solver.ScheduledCoursePart;
import fr.univartois.cril.tablebay.model.solver.TimeTableSolver;
import fr.univartois.cril.tablebay.model.teacher.Teacher;
import fr.univartois.cril.tablebay.repository.CoursePartRepository;
import fr.univartois.cril.tablebay.repository.RoomRepository;
import fr.univartois.cril.tablebay.repository.TeacherRepository;
import fr.univartois.cril.tablebay.model.solver.ScheduleViewDTO;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/schedule")
public class ScheduleController {

    private final CoursePartRepository coursePartRepository;
    private final TeacherRepository teacherRepository;
    private final RoomRepository roomRepository;

    public ScheduleController(CoursePartRepository coursePartRepository, TeacherRepository teacherRepository, RoomRepository roomRepository) {
        this.coursePartRepository = coursePartRepository;
        this.teacherRepository = teacherRepository;
        this.roomRepository = roomRepository;
    }

    @GetMapping
    public List<ScheduledCoursePart> generateSchedule() {
        List<CoursePart> courseParts = coursePartRepository.findAll();
        List<Teacher> teachers = teacherRepository.findAll();
        List<Room> rooms = roomRepository.findAll();

        int maxSlotsPerWeek = 5 * TimeTableSolver.MAX_SLOT_PER_DAY;

        TimeTableSolver solver = new TimeTableSolver(courseParts, teachers, rooms, maxSlotsPerWeek);
        solver.solve();

        return solver.getAllScheduledParts();
    }

    @GetMapping("/view")
    public List<ScheduleViewDTO> getReadableSchedule() {
        List<CoursePart> courseParts = coursePartRepository.findAll();
        List<Teacher> teachers = teacherRepository.findAll();
        List<Room> rooms = roomRepository.findAll();

        int maxSlotsPerWeek = 5 * TimeTableSolver.MAX_SLOT_PER_DAY;

        TimeTableSolver solver = new TimeTableSolver(courseParts, teachers, rooms, maxSlotsPerWeek);
        solver.solve();

        List<ScheduledCoursePart> parts = solver.getAllScheduledParts();

        return parts.stream().map(part -> {
            CoursePart cp = part.getCoursePart();

            String courseName = cp.getCourse() != null ? cp.getCourse().getName() : "Unknown";
            String type = cp.getType().name();
            String teacher = cp.getTeachers().isEmpty() ? "?" : cp.getTeachers().get(0).getName();
            String room = rooms.get(part.getRoomIndex().getValue()).getName();

            int slot = part.getStartTime().getValue();
            int dayIndex = slot / TimeTableSolver.MAX_SLOT_PER_DAY;
            int timeSlot = slot % TimeTableSolver.MAX_SLOT_PER_DAY;

            DayOfWeek day = DayOfWeek.of(dayIndex + 1);
            String time = String.format("%02d:%02d", 8 + (timeSlot / 2), (timeSlot % 2) * 30);

            return new ScheduleViewDTO(courseName, type, teacher, room, day.name(), time);
        }).collect(Collectors.toList());
    }
}
