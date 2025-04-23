package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.model.slots.BlockedSlot;
import fr.univartois.cril.tablebay.repository.BlockedSlotRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blocked-slots")
public class BlockedSlotController {

    private final BlockedSlotRepository repository;

    public BlockedSlotController(BlockedSlotRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public BlockedSlot create(@RequestBody BlockedSlot blockedSlot) {
        return repository.save(blockedSlot);
    }

    @GetMapping
    public List<BlockedSlot> getAll() {
        return repository.findAll();
    }
}
