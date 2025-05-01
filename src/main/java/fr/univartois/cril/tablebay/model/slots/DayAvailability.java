package fr.univartois.cril.tablebay.model.slots;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.io.Serializable;
import java.util.Arrays;

@Embeddable
public class DayAvailability implements Serializable {

    @Enumerated(EnumType.STRING)
    private Availability[] availability = new Availability[8]; // 8 créneaux par jour

    public DayAvailability() {
        Arrays.fill(availability, Availability.AVAILABLE);
    }

    public DayAvailability(int nbSlots) {
        availability = new Availability[nbSlots];
        Arrays.fill(availability, Availability.AVAILABLE);
    }

    public static DayAvailability newRegularDay(int nbSlots) {
        return new DayAvailability(nbSlots);
    }

    public static DayAvailability newVacationDay(int nbSlots) {
        DayAvailability day = new DayAvailability(nbSlots);
        Arrays.fill(day.availability, Availability.UNAVAILABLE);
        return day;
    }

    public Availability getAvailability(int slot) {
        return availability[slot];
    }

    public void setAvailability(int slot, Availability a) {
        availability[slot] = availability[slot].or(a);
    }

    public void setAllAvailability(Availability a) {
        Arrays.fill(availability, a);
    }

    public void copyTo(DayAvailability other) {
        for (int i = 0; i < availability.length; i++) {
            other.availability[i] = this.availability[i];
        }
    }

    public int countPossibleSlots() {
        int count = 0;
        for (Availability a : availability) {
            if (a != Availability.UNAVAILABLE) {
                count++;
            }
        }
        return count;
    }

    public int getAvailabilitySize() {
        return availability.length;
    }

    @Override
    public String toString() {
        return Arrays.toString(availability);
    }
}
