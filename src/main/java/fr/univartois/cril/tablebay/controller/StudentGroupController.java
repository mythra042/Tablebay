package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.dto.PromotionGroupDTO;
import fr.univartois.cril.tablebay.model.group.GroupType;
import fr.univartois.cril.tablebay.model.group.StudentGroup;
import fr.univartois.cril.tablebay.repository.StudentGroupRepository;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/groups")
public class StudentGroupController {

    private final StudentGroupRepository studentGroupRepository;

    public StudentGroupController(StudentGroupRepository studentGroupRepository) {
        this.studentGroupRepository = studentGroupRepository;
    }

    @PostMapping
    @Operation(summary = "Créer un groupe étudiant", description = "Ajoute un nouveau groupe d'étudiants sans les associer à une promotion.")
    public ResponseEntity<StudentGroup> createGroup(@RequestBody StudentGroup group) {
        return ResponseEntity.ok(studentGroupRepository.save(group));
    }

    @GetMapping
    @Operation(summary = "Lister les groupes étudiants", description = "Retourne tous les groupes d'étudiants enregistrés.")
    public List<StudentGroup> getAllGroups() {
        return studentGroupRepository.findAll();
    }

        @PostMapping("/promotion")
        @Operation(summary = "Créer des groupes pour une promotion", description = "Génère automatiquement les groupes pour une promotion donnée.")
    public ResponseEntity<List<StudentGroup>> createPromotion(@RequestBody PromotionGroupDTO dto) {
        List<StudentGroup> createdGroups = new ArrayList<>();

        // Groupe CM (la promo entière)
        StudentGroup cm = new StudentGroup();
        cm.setName(dto.getBaseName() + " - CM");
        cm.setType(GroupType.LECTURE);
        createdGroups.add(studentGroupRepository.save(cm));

        // Groupes TD
        for (int i = 1; i <= dto.getNbTd(); i++) {
            StudentGroup td = new StudentGroup();
            td.setName(dto.getBaseName() + " - TD " + i);
            td.setType(GroupType.TUTORIAL);
            StudentGroup savedTd = studentGroupRepository.save(td);
            createdGroups.add(savedTd);

            // Groupes TP associés à ce TD
            for (int j = 1; j <= dto.getNbTpPerTd(); j++) {
                StudentGroup tp = new StudentGroup();
                tp.setName(dto.getBaseName() + " - TD " + i + " - TP " + j);
                tp.setType(GroupType.PRACTICAL);
                createdGroups.add(studentGroupRepository.save(tp));
            }
        }

        return ResponseEntity.ok(createdGroups);
    }
}
