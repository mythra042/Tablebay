package fr.univartois.cril.tablebay.model.slots;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class BlockedSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int slotIndex;

    public BlockedSlot() {}

    public BlockedSlot(int slotIndex) {
        this.slotIndex = slotIndex;
    }

    public Long getId() {
        return id;
    }

    public int getSlotIndex() {
        return slotIndex;
    }

    public void setSlotIndex(int slotIndex) {
        this.slotIndex = slotIndex;
    }
}
