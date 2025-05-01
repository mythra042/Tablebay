package fr.univartois.cril.tablebay.model.slots;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.DayOfWeek;
import java.util.EnumMap;
import java.util.Map;

@Embeddable
public class WeekAvailability implements Serializable {

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "course_part_day_availability", joinColumns = @JoinColumn(name = "course_part_id"))
    @MapKeyColumn(name = "day_of_week")
    @Enumerated(EnumType.STRING)
    private Map<DayOfWeek, DayAvailability> week = new EnumMap<>(DayOfWeek.class);

    public WeekAvailability() {
        for (DayOfWeek day : DayOfWeek.values()) {
            week.put(day, new DayAvailability(20)); // ⚠️ adapte ici le nombre de slots
        }
    }

    public static WeekAvailability newRegularWeek(int nbSlots) {
        WeekAvailability week = new WeekAvailability();
        for (DayOfWeek day : DayOfWeek.values()) {
            week.week.put(day, DayAvailability.newRegularDay(nbSlots));
        }
        return week;
    }

    public static WeekAvailability newVacationWeek(int nbSlots) {
        WeekAvailability week = new WeekAvailability();
        for (DayOfWeek day : DayOfWeek.values()) {
            week.week.put(day, DayAvailability.newVacationDay(nbSlots));
        }
        return week;
    }

    public DayAvailability get(DayOfWeek day) {
        return week.get(day);
    }

    public void copyTo(WeekAvailability other) {
        for (DayOfWeek day : DayOfWeek.values()) {
            this.week.get(day).copyTo(other.week.get(day));
        }
    }

    public int countPossibleSlots() {
        int count = 0;
        for (DayAvailability day : week.values()) {
            count += day.countPossibleSlots();
        }
        return count;
    }

    public void setWeekendsUnavailable() {
        get(DayOfWeek.SATURDAY).setAllAvailability(Availability.UNAVAILABLE);
        get(DayOfWeek.SUNDAY).setAllAvailability(Availability.UNAVAILABLE);
    }

    public Map<DayOfWeek, DayAvailability> getWeek() {
        return week;
    }

    public void setWeek(Map<DayOfWeek, DayAvailability> week) {
        this.week = week;
    }
}
