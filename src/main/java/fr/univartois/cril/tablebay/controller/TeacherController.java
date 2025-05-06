package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.model.teacher.Teacher;
import fr.univartois.cril.tablebay.repository.TeacherRepository;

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
    public Teacher createTeacher(@RequestBody Teacher teacher) {
        return teacherRepository.save(teacher);
    }

    @GetMapping
    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    @PutMapping("/{id}/max-gaps")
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
