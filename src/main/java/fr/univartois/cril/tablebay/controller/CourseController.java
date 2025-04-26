package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.model.course.Course;
import fr.univartois.cril.tablebay.repository.CoursePartRepository;
import fr.univartois.cril.tablebay.repository.CourseRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseRepository courseRepository;

    public CourseController(CourseRepository courseRepository, CoursePartRepository coursePartRepository) {
        this.courseRepository = courseRepository;
    }

    // Création d'un cours
    @PostMapping
    public ResponseEntity<Course> createCourse(@RequestBody Course course) {
        // Log pour vérifier la création du cours
        System.out.println("Création du cours: " + course.getName() + " avec totalHours: " + course.getTotalHours());

        Course savedCourse = courseRepository.save(course);
        
        // Log pour vérifier l'ID généré
        System.out.println("Cours enregistré avec ID: " + savedCourse.getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(savedCourse); // Retourne le cours avec son ID généré
    }


    // Récupérer un cours avec le professeur complet
    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourse(@PathVariable Long id) {
        Optional<Course> course = courseRepository.findById(id);
        return course.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.notFound().build());
    }



    // Exception personnalisée pour générer une erreur 404
    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String message) {
            super(message);
        }
    }

}
