/*
 * TableBay - A Timetabling Application Based on Constraint Programming.
 * Copyright (c) 2024-2025 - CRIL, Univ Artois & CNRS.
 * All rights reserved.
 *
 * This library is free software; you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as
 * published by the Free Software Foundation; either version 3 of the
 * License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library.
 * If not, see http://www.gnu.org/licenses.
 */

package fr.univartois.cril.tablebay.entities.week;

import java.time.DayOfWeek;
import java.util.EnumMap;
import java.util.Map;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.MapKeyColumn;

/**
 * The WeekAvailability represents the availability status for all time slots of all days
 * in a week.
 *
 * @author Hugo Gibaszek
 * @author Jonathan Patyk
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Embeddable
public class WeekAvailability {

    /**
     * The map storing the availability for each day of the week.
     */
    @Enumerated(EnumType.STRING)
    @MapKeyColumn(name = "day_of_week")
    @ElementCollection(fetch = FetchType.EAGER)
    private Map<DayOfWeek, DayAvailability> weekDays = new EnumMap<>(DayOfWeek.class);

    /**
     * Creates a new WeekAvailability that is initially empty.
     */
    WeekAvailability() {
        // Nothing to do: initialization is handled in factory methods.
    }

    /**
     * Creates a new WeekAvailability for a regular week, with all its slots available for
     * all days, except on weekend days.
     *
     * @param nbSlots The number of time slots per day.
     *
     * @return A new WeekAvailability instance with all its slots set to
     *         {@link Availability#AVAILABLE} on week days and all slots set to
     *         {@link Availability#UNAVAILABLE} on weekends.
     */
    public static WeekAvailability newRegularWeek(int nbSlots) {
        WeekAvailability week = new WeekAvailability();

        for (DayOfWeek day : DayOfWeek.values()) {
            if (day.compareTo(DayOfWeek.SATURDAY) < 0) {
                week.weekDays.put(day, DayAvailability.newRegularDay(nbSlots));

            } else {
                week.weekDays.put(day, DayAvailability.newVacationDay(nbSlots));
            }
        }

        return week;
    }

    /**
     * Creates a new WeekAvailability for a vacation week, with all its slots unavailable
     * for all days.
     *
     * @param nbSlots The number of time slots per day.
     *
     * @return A new WeekAvailability instance with all its slots set to
     *         {@link Availability#UNAVAILABLE}.
     */
    public static WeekAvailability newVacationWeek(int nbSlots) {
        WeekAvailability week = new WeekAvailability();

        for (DayOfWeek day : DayOfWeek.values()) {
            week.weekDays.put(day, DayAvailability.newVacationDay(nbSlots));
        }

        return week;
    }

    /**
     * Sets the complete day availability map.
     * The existing availability data is replaced with the provided map.
     *
     * @param weekDays The day availability map to set.
     */
    public void setWeekDays(Map<DayOfWeek, DayAvailability> weekDays) {
        this.weekDays = weekDays;
    }

    /**
     * Gives the complete day availability map.
     *
     * @return The day availability map of this week.
     */
    public Map<DayOfWeek, DayAvailability> getWeekDays() {
        return weekDays;
    }

    /**
     * Gives the number of slots on which courses may be scheduled each day of this week.
     *
     * @return The number of slots per day.
     */
    public int getSlotsPerDay() {
        return get(DayOfWeek.MONDAY).length();
    }

    /**
     * Gives the DayAvailability for a specific day of this week.
     *
     * @param day The day of the week to retrieve the availability for.
     *
     * @return The DayAvailability for the specified day.
     */
    public DayAvailability get(DayOfWeek day) {
        return weekDays.get(day);
    }

    /**
     * Copies the availability data of this week to another WeekAvailability instance.
     * All availability data of each day is copied from this instance to the target
     * instance.
     *
     * @param other The target WeekAvailability to copy data to.
     */
    public void copyTo(WeekAvailability other) {
        for (DayOfWeek day : DayOfWeek.values()) {
            this.weekDays.get(day).copyTo(other.weekDays.get(day));
        }
    }

    /**
     * Creates a duplicate of this WeekAvailability instance.
     * The duplicate has the same availability data as this instance.
     *
     * @return A new WeekAvailability instance that is a duplicate of this one.
     */
    public WeekAvailability duplicate() {
        WeekAvailability copy = newRegularWeek(weekDays.get(DayOfWeek.MONDAY).length());
        this.copyTo(copy);
        return copy;
    }

    /**
     * Counts the number of time slots that are not {@link Availability#UNAVAILABLE}.
     * This includes {@link Availability#AVAILABLE} and any other availability states
     * except {@link Availability#UNAVAILABLE}.
     *
     * @return The number of potentially available time slots for this week.
     */
    public int countPossibleSlots() {
        int count = 0;
        for (DayAvailability availability : weekDays.values()) {
            count += availability.countPossibleSlots();
        }
        return count;
    }

}
