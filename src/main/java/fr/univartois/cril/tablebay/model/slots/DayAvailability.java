package fr.univartois.cril.tablebay.model.slots;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.io.Serializable;
import java.util.Arrays;

/**
 * Represents the availability status for all time slots within a single day.
 */
@Embeddable
public class DayAvailability implements Serializable {

    @Enumerated(EnumType.STRING)
    private Availability[] availability = new Availability[20];

    /**
     * Default constructor that creates a day with 20 time slots, all initially set to AVAILABLE.
     */
    public DayAvailability() {
        Arrays.fill(availability, Availability.AVAILABLE);
    }

    /**
     * Constructor that creates a day with a specified number of time slots, all initially set to AVAILABLE.
     *
     * @param nbSlots the number of time slots for this day
     */
    public DayAvailability(int nbSlots) {
        availability = new Availability[nbSlots];
        Arrays.fill(availability, Availability.AVAILABLE);
    }

    /**
     * Factory method to create a regular day with all slots available.
     *
     * @param nbSlots the number of time slots for this day
     * @return a new DayAvailability instance with all slots set to AVAILABLE
     */
    public static DayAvailability newRegularDay(int nbSlots) {
        return new DayAvailability(nbSlots);
    }

    /**
     * Factory method to create a vacation day with all slots unavailable.
     *
     * @param nbSlots the number of time slots for this day
     * @return a new DayAvailability instance with all slots set to UNAVAILABLE
     */
    public static DayAvailability newVacationDay(int nbSlots) {
        DayAvailability day = new DayAvailability(nbSlots);
        Arrays.fill(day.availability, Availability.UNAVAILABLE);
        return day;
    }

    /**
     * Gets the availability status for a specific time slot.
     *
     * @param slot the index of the time slot
     * @return the Availability status for the specified slot
     */
    public Availability getAvailability(int slot) {
        return availability[slot];
    }

    /**
     * Sets the availability for a specific time slot using logical OR operation.
     * The new availability is combined with the existing availability using the or() method.
     *
     * @param slot the index of the time slot (0-based)
     * @param a the availability status to apply
     * @throws ArrayIndexOutOfBoundsException if slot index is invalid
     */
    public void setAvailability(int slot, Availability a) {
        availability[slot] = availability[slot].or(a);
    }

    /**
     * Sets all time slots to the specified availability status.
     *
     * @param a the availability status to apply to all slots
     */
    public void setAllAvailability(Availability a) {
        Arrays.fill(availability, a);
    }

    /**
     * Copies this day's availability data to another DayAvailability instance.
     *
     * @param other the target DayAvailability to copy data to
     */
    public void copyTo(DayAvailability other) {
        for (int i = 0; i < availability.length; i++) {
            other.availability = Arrays.copyOf(this.availability, this.availability.length);
        }
    }

    /**
     * Counts the number of time slots that are not UNAVAILABLE.
     * This includes both AVAILABLE and any other availability states except UNAVAILABLE.
     *
     * @return the number of potentially bookable time slots
     */
    public int countPossibleSlots() {
        int count = 0;
        for (Availability a : availability) {
            if (a != Availability.UNAVAILABLE) {
                count++;
            }
        }
        return count;
    }

    /**
     * Gets the total number of time slots in this day.
     *
     * @return the length of the availability array
     */
    public int getAvailabilitySize() {
        return availability.length;
    }

    @Override
    public String toString() {
        return Arrays.toString(availability);
    }
}