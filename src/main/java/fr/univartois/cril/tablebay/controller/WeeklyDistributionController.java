package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.dto.WeeklyDistributionDTO;
import fr.univartois.cril.tablebay.model.course.Course;
import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.course.CourseType;
import fr.univartois.cril.tablebay.repository.CourseRepository;
import fr.univartois.cril.tablebay.repository.CoursePartRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/api/courses")
public class WeeklyDistributionController {

    private final CourseRepository courseRepository;
    private final CoursePartRepository coursePartRepository;

    public WeeklyDistributionController(CourseRepository courseRepository, CoursePartRepository coursePartRepository) {
        this.courseRepository = courseRepository;
        this.coursePartRepository = coursePartRepository;
    }

    @PostMapping("/{id}/weekly-distribution")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setWeeklyDistribution(@PathVariable Long id, @RequestBody WeeklyDistributionDTO dto) {
        // Ajout d'un log pour vérifier l'ID reçu
        System.out.println("Reçu ID du cours pour weekly-distribution: " + id);
    
        Optional<Course> courseOptional = courseRepository.findById(id);
    
        if (courseOptional.isEmpty()) {
            // Ajout d'un log si le cours n'est pas trouvé
            System.out.println("Aucun cours trouvé avec l'ID: " + id);
            throw new ResourceNotFoundException("Course not found with id " + id);  // 404 si le cours n'est pas trouvé
        } else {
            // Ajout d'un log si le cours est trouvé
            System.out.println("Cours trouvé avec l'ID: " + id + " - " + courseOptional.get().getName());
    
            // On crée les CourseParts pour chaque créneau
            Course course = courseOptional.get();
            createCoursePart(course, CourseType.LECTURE, dto.getLecture(), true);
            createCoursePart(course, CourseType.TUTORIAL, dto.getTutorial(), false);
            createCoursePart(course, CourseType.PRACTICAL, dto.getPractical(), true);
        }
    }
    

    // Méthode pour créer un CoursePart avec contiguïté
    private void createCoursePart(Course course, CourseType type, int nbSlots, boolean isContiguous) {
        if (nbSlots <= 0) return;  // Si nbSlots <= 0, on ne crée pas de CoursePart
        CoursePart part = new CoursePart(type, 2, nbSlots); // 2 = durée par défaut pour un créneau
        part.setCourse(course); // Lier le CoursePart au Course
        
        // Ajouter la logique de contiguïté ici (si c'est true, les créneaux doivent être contigus)
        if (isContiguous) {
            part.setContiguous(true);
        }

        // Ajout d'un professeur si disponible
        if (course.getResponsible() != null) {
            part.setTeacher(course.getResponsible()); // Assignation du professeur responsable au CoursePart
        }
        
        coursePartRepository.save(part); // Sauvegarder le CoursePart dans la base de données
    }

    // Exception personnalisée pour générer une erreur 404
    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String message) {
            super(message);
        }
    }
}
