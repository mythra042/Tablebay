/*
 * TableBay - A Timetabling Application Based on Constraint Programming.
 * Copyright (c) 2024-2026 - CRIL, Univ Artois & CNRS.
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
import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * The CalendarWeek represents a specific week in the calendar.
 * It allows to map a timetable week to actual dates and manage week-specific
 * availability.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Entity
public class CalendarWeek {

    /**
     * The unique identifier of this CalendarWeek.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The start date of this week (Monday).
     */
    private LocalDate startDate;

    /**
     * The base availability for this week, based on the institution's calendar.
     */
    @Embedded
    private WeekAvailability baseAvailability;

    /**
     * Indicates whether this week's schedule is locked (immutable).
     */
    private boolean locked;

    /**
     * Creates a new CalendarWeek starting at the given date.
     *
     * @param startDate The start date of the week (Monday).
     *
     * @return The created CalendarWeek instance.
     *
     * @throws IllegalArgumentException If {@code startDate} is not a Monday.
     */
    public static CalendarWeek startingAt(LocalDate startDate) {
        if (startDate.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw new IllegalArgumentException("First day of week must be Monday");
        }

        var week = new CalendarWeek();
        week.setStartDate(startDate);
        return week;
    }

    /**
     * Creates a new CalendarWeek from the given week number and year.
     *
     * @param weekNumber The week number in the year.
     * @param year The year of the week.
     *
     * @return The created CalendarWeek instance.
     */
    public static CalendarWeek fromNumber(int weekNumber, int year) {
        var week = new CalendarWeek();
        var startDate = LocalDate.of(year, 1, 1)
                .with(IsoFields.WEEK_OF_WEEK_BASED_YEAR, weekNumber)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        week.setStartDate(startDate);
        return week;
    }

    /**
     * Sets the unique identifier of this week.
     *
     * @param id The unique identifier to set.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gives the unique identifier of this week.
     *
     * @return The unique identifier of this week.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the start date of this week (Monday).
     *
     * @param startDate The start date to set.
     */
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    /**
     * Gives the start date of this week (Monday).
     *
     * @return The start date of this week.
     */
    public LocalDate getStartDate() {
        return startDate;
    }

    /**
     * Gives the week number in the year for this week.
     *
     * @return The week number in the year.
     */
    public int getWeekNumber() {
        return startDate.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
    }

    /**
     * Gives the year for this week.
     *
     * @return The year of this week.
     */
    public int getYear() {
        return startDate.get(IsoFields.WEEK_BASED_YEAR);
    }

    /**
     * Sets the base availability for this week.
     *
     * @param baseAvailability The base availability to set.
     */
    public void setBaseAvailability(WeekAvailability baseAvailability) {
        this.baseAvailability = baseAvailability;
    }

    /**
     * Gives the base availability for this week.
     *
     * @return The base availability for this week.
     */
    public WeekAvailability getBaseAvailability() {
        return baseAvailability;
    }

    /**
     * Checks whether a slot in this week is available for scheduling.
     *
     * @param day The day of the week for which to check availability.
     * @param slotIndex The index of the slot in the day.
     *
     * @return Whether the slot is available.
     */
    public boolean isAvailableFor(DayOfWeek day, int slotIndex) {
        DayAvailability dayAvailability = baseAvailability.get(day);
        Availability slotAvailability = dayAvailability.getAvailability(slotIndex);
        return slotAvailability != Availability.UNAVAILABLE;
    }

    /**
     * Gives the number of slots on which courses may be scheduled each day of this week.
     *
     * @return The number of slots per day.
     */
    public int getSlotsPerDay() {
        return baseAvailability.getSlotsPerDay();
    }

    /**
     * Sets whether this week's schedule is locked (immutable).
     *
     * @param locked Whether to lock this week's schedule.
     */
    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    /**
     * Indicates whether this week's schedule is locked (immutable).
     *
     * @return Whether this week's schedule is locked.
     */
    public boolean isLocked() {
        return locked;
    }

}
