package fr.univartois.cril.tablebay.dto;

import fr.univartois.cril.tablebay.model.slots.Availability;

import java.util.Map;

public class AvailabilityDTO {

    private Map<Integer, Availability> availabilities;

    public AvailabilityDTO() {
    }

    public AvailabilityDTO(Map<Integer, Availability> availabilities) {
        this.availabilities = availabilities;
    }

    public Map<Integer, Availability> getAvailabilities() {
        return availabilities;
    }

    public void setAvailabilities(Map<Integer, Availability> availabilities) {
        this.availabilities = availabilities;
    }
}
