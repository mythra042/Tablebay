package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.model.teacher.Teacher;
import fr.univartois.cril.tablebay.repository.TeacherRepository;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/teachers")
public class TeacherController {

    private final TeacherRepository teacherRepository;

    public TeacherController(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    @PostMapping
    @Operation(summary = "Créer un enseignant", description = "Ajoute un nouvel enseignant dans le système.")
    public Teacher createTeacher(@RequestBody Teacher teacher) {
        return teacherRepository.save(teacher);
    }

    @GetMapping
    @Operation(summary = "Lister les enseignants", description = "Retourne tous les enseignants enregistrés.")
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    @PutMapping("/{id}/max-gaps")
    @Operation(summary = "Définir les trous horaires", description = "Fixe le nombre maximal de créneaux vides pour un enseignant.")
    public ResponseEntity<Void> updateMaxGaps(@PathVariable Long id, @RequestBody Integer newMaxGaps) {
        Optional<Teacher> teacherOptional = teacherRepository.findById(id);
        if (teacherOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Teacher teacher = teacherOptional.get();
        teacher.setMaxGaps(newMaxGaps);
        teacherRepository.save(teacher);

        return ResponseEntity.ok().build();
    }

}
