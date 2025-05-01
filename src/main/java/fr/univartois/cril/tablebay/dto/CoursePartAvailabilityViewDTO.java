package fr.univartois.cril.tablebay.dto;

import fr.univartois.cril.tablebay.model.slots.Availability;

public class CoursePartAvailabilityViewDTO {

    private int slotIndex;
    private String day;
    private String time;
    private Availability availability;

    public CoursePartAvailabilityViewDTO(int slotIndex, String day, String time, Availability availability) {
        this.slotIndex = slotIndex;
        this.day = day;
        this.time = time;
        this.availability = availability;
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

    public Availability getAvailability() {
        return availability;
    }
}
