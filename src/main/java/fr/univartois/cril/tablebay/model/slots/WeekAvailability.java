package fr.univartois.cril.tablebay.model.slots;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.DayOfWeek;
import java.util.EnumMap;
import java.util.Map;

/**
 * Represents the availability status for all days of the week
 */
@Embeddable
public class WeekAvailability implements Serializable {

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "course_part_day_availability", joinColumns = @JoinColumn(name = "course_part_id"))
    @MapKeyColumn(name = "day_of_week")
    @Enumerated(EnumType.STRING)
    private Map<DayOfWeek, DayAvailability> week = new EnumMap<>(DayOfWeek.class);

    /**
     * Default constructor that creates a week with all days initialized to 20 time slots each,
     * with all slots initially set to AVAILABLE.
     */
    public WeekAvailability() {
        for (DayOfWeek day : DayOfWeek.values()) {
            week.put(day, new DayAvailability(20));
        }
    }

    /**
     * Factory method to create a regular week with all slots available for all days.
     *
     * @param nbSlots the number of time slots per day
     * @return a new WeekAvailability instance with all slots set to AVAILABLE for all days
     */
    public static WeekAvailability newRegularWeek(int nbSlots) {
        WeekAvailability week = new WeekAvailability();
        for (DayOfWeek day : DayOfWeek.values()) {
            week.week.put(day, DayAvailability.newRegularDay(nbSlots));
        }
        return week;
    }

    /**
     * Factory method to create a vacation week with all slots unavailable for all days.
     *
     * @param nbSlots the number of time slots per day
     * @return a new WeekAvailability instance with all slots set to UNAVAILABLE for all days
     */
    public static WeekAvailability newVacationWeek(int nbSlots) {
        WeekAvailability week = new WeekAvailability();
        for (DayOfWeek day : DayOfWeek.values()) {
            week.week.put(day, DayAvailability.newVacationDay(nbSlots));
        }
        return week;
    }

    /**
     * Gets the DayAvailability for a specific day of the week.
     *
     * @param day the day of the week to retrieve availability for
     * @return the DayAvailability object for the specified day, or null if not found
     */
    public DayAvailability get(DayOfWeek day) {
        return week.get(day);
    }

    /**
     * Copies this week's availability data to another WeekAvailability instance.
     * All day availability data is copied from this instance to the target instance.
     *
     * @param other the target WeekAvailability to copy data to
     */
    public void copyTo(WeekAvailability other) {
        for (DayOfWeek day : DayOfWeek.values()) {
            this.week.get(day).copyTo(other.week.get(day));
        }
    }

    /**
     * Counts the total number of possible time slots across all days of the week.
     * This includes all slots that are not UNAVAILABLE across all seven days.
     *
     * @return the total number of potentially bookable time slots for the entire week
     */
    public int countPossibleSlots() {
        int count = 0;
        for (DayAvailability day : week.values()) {
            count += day.countPossibleSlots();
        }
        return count;
    }

    /**
     * Sets all time slots for Saturday and Sunday to UNAVAILABLE.
     * This is a convenience method for blocking weekend availability.
     */
    public void setWeekendsUnavailable() {
        get(DayOfWeek.SATURDAY).setAllAvailability(Availability.UNAVAILABLE);
        get(DayOfWeek.SUNDAY).setAllAvailability(Availability.UNAVAILABLE);
    }

    /**
     * Gets the complete week availability map.
     *
     * @return a map containing DayAvailability objects keyed by DayOfWeek
     */
    public Map<DayOfWeek, DayAvailability> getWeek() {
        return week;
    }

    /**
     * Sets the complete week availability map.
     * Replaces the existing week data with the provided map.
     *
     * @param week a map containing DayAvailability objects keyed by DayOfWeek
     */
    public void setWeek(Map<DayOfWeek, DayAvailability> week) {
        this.week = week;
    }
}