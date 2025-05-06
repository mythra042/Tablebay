package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.model.week.Week;
import fr.univartois.cril.tablebay.repository.WeekRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/weeks")
public class WeekController {

    private final WeekRepository weekRepository;

    public WeekController(WeekRepository weekRepository) {
        this.weekRepository = weekRepository;
    }

    // Lister toutes les semaines
    @GetMapping
    public List<Week> getAllWeeks() {
        return weekRepository.findAll();
    }

    // Créer une nouvelle semaine
    @PostMapping
    public Week createWeek(@RequestBody Week week) {
        return weekRepository.save(week);
    }

    // Verrouiller une semaine
    @PutMapping("/{id}/lock")
    public ResponseEntity<Week> lockWeek(@PathVariable Long id) {
        Optional<Week> optionalWeek = weekRepository.findById(id);
        if (optionalWeek.isPresent()) {
            Week week = optionalWeek.get();
            week.setLocked(true);
            return ResponseEntity.ok(weekRepository.save(week));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Déverrouiller une semaine
    @PutMapping("/{id}/unlock")
    public ResponseEntity<Week> unlockWeek(@PathVariable Long id) {
        Optional<Week> optionalWeek = weekRepository.findById(id);
        if (optionalWeek.isPresent()) {
            Week week = optionalWeek.get();
            week.setLocked(false);
            return ResponseEntity.ok(weekRepository.save(week));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Supprimer une semaine
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWeek(@PathVariable Long id) {
        if (weekRepository.existsById(id)) {
            weekRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
