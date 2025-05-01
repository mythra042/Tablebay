package fr.univartois.cril.tablebay.dto;

import fr.univartois.cril.tablebay.model.slots.Availability;
import java.util.Map;

public class CoursePartAvailabilityDTO {

    private Map<Integer, Availability> availabilities;

    public CoursePartAvailabilityDTO() {}

    public CoursePartAvailabilityDTO(Map<Integer, Availability> availabilities) {
        this.availabilities = availabilities;
    }

    public Map<Integer, Availability> getAvailabilities() {
        return availabilities;
    }

    public void setAvailabilities(Map<Integer, Availability> availabilities) {
        this.availabilities = availabilities;
    }
}
