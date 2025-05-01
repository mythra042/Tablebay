package fr.univartois.cril.tablebay.dto;

public class BlockedSlotViewDTO {

    private int slotIndex;
    private String day;
    private String time;

    public BlockedSlotViewDTO(int slotIndex, String day, String time) {
        this.slotIndex = slotIndex;
        this.day = day;
        this.time = time;
    }

    public int getSlotIndex() {
        return slotIndex;
    }

    public String getDay() {
        return day;
    }

    public String getTime() {
        return time;
    }
}
