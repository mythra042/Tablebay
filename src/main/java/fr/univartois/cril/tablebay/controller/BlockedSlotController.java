package fr.univartois.cril.tablebay.controller;

import fr.univartois.cril.tablebay.dto.BlockedSlotViewDTO;
import fr.univartois.cril.tablebay.model.slots.BlockedSlot;
import fr.univartois.cril.tablebay.repository.BlockedSlotRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blocked-slots")
public class BlockedSlotController {

    private final BlockedSlotRepository BlockedSlotRepository;

    public BlockedSlotController(BlockedSlotRepository repository) {
        this.BlockedSlotRepository = repository;
    }

    @PostMapping
    public BlockedSlot create(@RequestBody BlockedSlot blockedSlot) {
        return BlockedSlotRepository.save(blockedSlot);
    }

    @GetMapping
    public List<BlockedSlotViewDTO> getAllBlockedSlotsReadable() {
        return BlockedSlotRepository.findAll().stream()
            .map(slot -> {
                int index = slot.getSlotIndex();
                int dayIndex = index / 8;
                int timeIndex = index % 8;

                String day = switch (dayIndex) {
                    case 0 -> "LUNDI";
                    case 1 -> "MARDI";
                    case 2 -> "MERCREDI";
                    case 3 -> "JEUDI";
                    case 4 -> "VENDREDI";
                    default -> "INCONNU";
                };

                int hour = 8 + (timeIndex / 2);
                int minute = (timeIndex % 2) * 30;
                String time = String.format("%02d:%02d", hour, minute);

                return new BlockedSlotViewDTO(index, day, time);
            })
            .toList();
    }

    
}
