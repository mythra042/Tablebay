package fr.univartois.cril.tablebay.model.teacher;

import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.slots.Availability;
import fr.univartois.cril.tablebay.model.slots.DayAvailability;
import fr.univartois.cril.tablebay.model.slots.WeekAvailability;
import fr.univartois.cril.tablebay.model.solver.TimeTableSolver;
import jakarta.persistence.*;

import java.time.DayOfWeek;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
public class Teacher {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String surname;
    private String email;
    private String password;
    private int minSlots;
    private int maxTaughtDays;
    private int maxGaps;

    @Transient
    @JsonIgnore
    private WeekAvailability availability = WeekAvailability.newRegularWeek(TimeTableSolver.MAX_SLOT_PER_DAY);


    public Teacher() {}

    public Teacher(String name, String surname, String email, String password,
                   int minSlots, int maxTaughtDays, WeekAvailability availability) {
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.password = password;
        this.minSlots = minSlots;
        this.maxTaughtDays = maxTaughtDays;
        this.availability = availability;
    }

    public Teacher(String name, String surname, String email, String password,
                   int minSlots, int maxTaughtDays, WeekAvailability availability,int maxGaps) {
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.password = password;
        this.minSlots = minSlots;
        this.maxTaughtDays = maxTaughtDays;
        this.availability = availability;
        this.maxGaps=maxGaps;
    }
    // Getters and Setters

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public int getMinSlots() {
        return minSlots;
    }

    public int getMaxTaughtDays() {
        return maxTaughtDays;
    }

    public int getMaxGaps() {
        return maxGaps;
    }

    public WeekAvailability getAvailability() {
        return availability;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setMinSlots(int minSlots) {
        this.minSlots = minSlots;
    }

    public void setMaxTaughtDays(int maxTaughtDays) {
        this.maxTaughtDays = maxTaughtDays;
    }

    public void setMaxGaps(int maxGaps) {
        this.maxGaps = maxGaps;
    }

    public void setAvailability(WeekAvailability availability) {
        this.availability = availability;
    }

    /**
     * Checks whether the teacher is available for a given slot index
     * The index must be between 0-7
     * @param slotIndex The index of the slot in the weekly timetable
     * @return true if the teacher is available at the given slot false otherwise
     * @throws IllegalArgumentException if the slot index is invalid
     */
    public boolean isAvailableForCourse(int slotIndex) {
        int slotsPerDay = TimeTableSolver.MAX_SLOT_PER_DAY;
        if (slotIndex < 0 || slotIndex >= 7 * slotsPerDay) {
            throw new IllegalArgumentException("Invalid slot index: " + slotIndex);
        }

        DayOfWeek day = DayOfWeek.of((slotIndex / slotsPerDay) + 1);
        int indexInDay = slotIndex % slotsPerDay;

        DayAvailability dayAvailability = availability.get(day);
        if (indexInDay >= dayAvailability.getAvailabilitySize()) {
            return false;
        }

        Availability slotAvailability = dayAvailability.getAvailability(indexInDay);
        return slotAvailability != Availability.UNAVAILABLE;
    }
}
