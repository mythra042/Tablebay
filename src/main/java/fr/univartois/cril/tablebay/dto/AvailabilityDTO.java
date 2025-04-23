package fr.univartois.cril.tablebay.dto;

import fr.univartois.cril.tablebay.model.slots.Availability;

import java.util.Map;

public class AvailabilityDTO {

    private Map<String, Availability> availabilities;

    public AvailabilityDTO() {
    }

    public AvailabilityDTO(Map<String, Availability> availabilities) {
        this.availabilities = availabilities;
    }

    public Map<String, Availability> getAvailabilities() {
        return availabilities;
    }

    public void setAvailabilities(Map<String, Availability> availabilities) {
        this.availabilities = availabilities;
    }
}
