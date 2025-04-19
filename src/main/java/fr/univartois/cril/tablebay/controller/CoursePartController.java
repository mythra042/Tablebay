package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.repository.CoursePartRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/course-parts")
public class CoursePartController {

    private final CoursePartRepository coursePartRepository;

    public CoursePartController(CoursePartRepository coursePartRepository) {
        this.coursePartRepository = coursePartRepository;
    }

    @PostMapping
    public CoursePart createCoursePart(@RequestBody CoursePart coursePart) {
        return coursePartRepository.save(coursePart);
    }

    @GetMapping
    public List<CoursePart> getAllCourseParts() {
        return coursePartRepository.findAll();
    }
}
