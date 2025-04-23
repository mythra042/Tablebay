package fr.univartois.cril.tablebay.repository;

import fr.univartois.cril.tablebay.model.slots.BlockedSlot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlockedSlotRepository extends JpaRepository<BlockedSlot, Long> {
}
