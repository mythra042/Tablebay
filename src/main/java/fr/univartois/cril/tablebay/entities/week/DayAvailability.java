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

import java.util.Arrays;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OrderColumn;

/**
 * The DayAvailability represents the availability status for all time slots of a day.
 *
 * @author Hugo Gibaszek
 * @author Jonathan Patyk
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Embeddable
public class DayAvailability {

    /**
     * The default number of time slots in a day.
     */
    public static final int DEFAULT_SLOT_NUMBER = 48;

    /**
     * The availability status for each time slot in the day.
     */
    @OrderColumn
    @Enumerated(EnumType.STRING)
    private Availability[] availabilities;

    /**
     * Creates a new DayAvailability with the default number of time slots.
     * All slots are initially set to {@link Availability#AVAILABLE}.
     */
    DayAvailability() {
        this(DEFAULT_SLOT_NUMBER);
    }

    /**
     * Creates a new DayAvailability with the given number of time slots.
     * All slots are initially set to {@link Availability#AVAILABLE}.
     *
     * @param nbSlots The number of time slots for the day.
     */
    DayAvailability(int nbSlots) {
        this.availabilities = new Availability[nbSlots];
        Arrays.fill(this.availabilities, Availability.AVAILABLE);
    }

    /**
     * Creates a new regular day with all its slots available.
     *
     * @param nbSlots The number of time slots for the day.
     *
     * @return A new DayAvailability instance with all its slots set to
     *         {@link Availability#AVAILABLE}.
     */
    public static DayAvailability newRegularDay(int nbSlots) {
        return new DayAvailability(nbSlots);
    }

    /**
     * Creates a new vacation day with all its slots unavailable.
     *
     * @param nbSlots The number of time slots for the day.
     *
     * @return A new DayAvailability instance with all its slots set to
     *         {@link Availability#UNAVAILABLE}.
     */
    public static DayAvailability newVacationDay(int nbSlots) {
        DayAvailability day = new DayAvailability(nbSlots);
        day.setAllAvailabilities(Availability.UNAVAILABLE);
        return day;
    }

    /**
     * Sets all the time slots of this day to the specified availability status.
     *
     * @param availability The availability status to apply to all slots.
     */
    public void setAllAvailabilities(Availability availability) {
        Arrays.fill(availabilities, availability);
    }

    /**
     * Sets the availability for a specific time slot of this day.
     *
     * @param slot The index of the time slot to set.
     * @param availability The availability status to apply.
     */
    public void setAvailability(int slot, Availability availability) {
        availabilities[slot] = availability;
    }

    /**
     * Gives the availability status for a specific time slot of this day.
     *
     * @param slot The index of the time slot to get.
     *
     * @return The availability status for the given slot.
     */
    public Availability getAvailability(int slot) {
        return availabilities[slot];
    }

    /**
     * Copies the availability data of this day to another DayAvailability instance.
     *
     * @param other The target DayAvailability to copy data to.
     */
    public void copyTo(DayAvailability other) {
        System.arraycopy(availabilities, 0, other.availabilities, 0, availabilities.length);
    }

    /**
     * Gives the length of this day, measured in number of time slots.
     *
     * @return The length of this day.
     */
    public int length() {
        return availabilities.length;
    }

    /**
     * Counts the number of time slots that are not {@link Availability#UNAVAILABLE}.
     * This includes {@link Availability#AVAILABLE} and any other availability states
     * except {@link Availability#UNAVAILABLE}.
     *
     * @return The number of potentially available time slots for this day.
     */
    public int countPossibleSlots() {
        int count = 0;
        for (Availability availability : availabilities) {
            if (availability != Availability.UNAVAILABLE) {
                count++;
            }
        }
        return count;
    }

    /*
     * (non-Javadoc)
     *
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return Arrays.toString(availabilities);
    }

}
