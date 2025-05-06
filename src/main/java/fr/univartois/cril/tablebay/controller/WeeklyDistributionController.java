package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.dto.WeeklyDistributionDTO;
import fr.univartois.cril.tablebay.model.course.Course;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.course.CoursePartOrder;
import fr.univartois.cril.tablebay.model.course.CourseType;
import fr.univartois.cril.tablebay.model.week.Week;
import fr.univartois.cril.tablebay.repository.CourseRepository;
import fr.univartois.cril.tablebay.repository.CoursePartRepository;
import fr.univartois.cril.tablebay.repository.WeekRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/api/courses")
public class WeeklyDistributionController {

    private final CourseRepository courseRepository;
    private final CoursePartRepository coursePartRepository;
    private final WeekRepository weekRepository;

    public WeeklyDistributionController(CourseRepository courseRepository, CoursePartRepository coursePartRepository, WeekRepository weekRepository) {
        this.courseRepository = courseRepository;
        this.coursePartRepository = coursePartRepository;
        this.weekRepository = weekRepository;
    }

    @PostMapping("/{id}/weekly-distribution")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setWeeklyDistribution(@PathVariable Long id,
                                       @RequestParam Long weekId,
                                       @RequestBody WeeklyDistributionDTO dto) {
        System.out.println("Reçu ID du cours pour weekly-distribution: " + id);

        Optional<Course> courseOptional = courseRepository.findById(id);
        Optional<Week> weekOptional = weekRepository.findById(weekId);

        if (courseOptional.isEmpty()) {
            System.out.println("Aucun cours trouvé avec l'ID: " + id);
            throw new ResourceNotFoundException("Course not found with id " + id);
        }

        if (weekOptional.isEmpty()) {
            System.out.println("Aucune semaine trouvée avec l'ID: " + weekId);
            throw new ResourceNotFoundException("Week not found with id " + weekId);
        }

        Week week = weekOptional.get();
        if (week.isLocked()) {
            System.out.println("La semaine est verrouillée et ne peut pas être modifiée.");
            throw new LockedWeekException("Week with id " + weekId + " is locked.");
        }

        Course course = courseOptional.get();
        System.out.println("Cours trouvé avec l'ID: " + id + " - " + course.getName());

        createCoursePart(course, CourseType.LECTURE, dto.getLecture(), true, week, dto);
        createCoursePart(course, CourseType.TUTORIAL, dto.getTutorial(), false, week, dto);
        createCoursePart(course, CourseType.PRACTICAL, dto.getPractical(), true, week, dto);
    }

    private void createCoursePart(Course course, CourseType type, int nbSlots, boolean isContiguous, Week week, WeeklyDistributionDTO dto) {
        if (nbSlots <= 0) return;

        CoursePart part = new CoursePart(type, 2, nbSlots);
        part.setCourse(course);
        part.setWeek(week);

        // Définir l’ordre
        switch (type) {
            case LECTURE -> part.setOrder(dto.getLectureOrder() != null ? dto.getLectureOrder() : CoursePartOrder.FIRST);
            case TUTORIAL -> part.setOrder(dto.getTutorialOrder() != null ? dto.getTutorialOrder() : CoursePartOrder.SECOND);
            case PRACTICAL -> part.setOrder(dto.getPracticalOrder() != null ? dto.getPracticalOrder() : CoursePartOrder.THIRD);
        }
        

        if (isContiguous) {
            part.setContiguous(true);
        }

        if (course.getResponsible() != null) {
            part.setTeacher(course.getResponsible());
        }

        coursePartRepository.save(part);
    }

    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String message) {
            super(message);
        }
    }

    public static class LockedWeekException extends RuntimeException {
        public LockedWeekException(String message) {
            super(message);
        }
    }

    @ExceptionHandler(LockedWeekException.class)
    public ResponseEntity<String> handleLockedWeekException(LockedWeekException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }
}
