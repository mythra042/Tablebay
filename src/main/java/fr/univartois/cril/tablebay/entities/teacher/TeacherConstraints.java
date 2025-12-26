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

package fr.univartois.cril.tablebay.entities.teacher;

import java.time.DayOfWeek;

import fr.univartois.cril.tablebay.entities.week.Availability;
import fr.univartois.cril.tablebay.entities.week.CalendarWeek;
import fr.univartois.cril.tablebay.entities.week.DayAvailability;
import fr.univartois.cril.tablebay.entities.week.WeekAvailability;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * The TeacherConstraints gathers all the constraints of a teacher for a specific week.
 *
 * @author Hugo Gibaszek
 * @author Jonathan Patyk
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Entity
public class TeacherConstraints {

    /**
     * The unique identifier of these teacher constraints.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The teacher these constraints belong to.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    private Teacher teacher;

    /**
     * The week these constraints apply to.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    private CalendarWeek week;

    /**
     * The availability of the teacher during the week.
     */
    @Embedded
    private WeekAvailability availability;

    /**
     * The maximum number of days the teacher would like to teach in the week.
     * If zero or negative, no constraint is applied.
     */
    private int maxTaughtDays;

    /**
     * The maximum number of gaps the teacher would like to have in the week.
     * If zero or negative, no constraint is applied.
     */
    private int maxGaps;

    /**
     * Sets the unique identifier of these teacher constraints.
     *
     * @param id The unique identifier to set.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gives the unique identifier of these teacher constraints.
     *
     * @return The unique identifier of these teacher constraints.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the teacher these constraints belong to.
     *
     * @param teacher The teacher to set.
     */
    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    /**
     * Gives the teacher these constraints belong to.
     *
     * @return These constraints' teacher.
     */
    public Teacher getTeacher() {
        return teacher;
    }

    /**
     * Sets the week these constraints apply to.
     *
     * @param week The week to set.
     */
    public void setWeek(CalendarWeek week) {
        this.week = week;
    }

    /**
     * Gives the week these constraints apply to.
     *
     * @return The week these constraints apply to.
     */
    public CalendarWeek getWeek() {
        return week;
    }

    /**
     * Sets the availability of the teacher during the week.
     *
     * @param availability The availability to set.
     */
    public void setAvailability(WeekAvailability availability) {
        this.availability = availability;
    }

    /**
     * Gives the availability of the teacher during the week.
     *
     * @return The availability of the teacher during the week.
     */
    public WeekAvailability getAvailability() {
        return availability;
    }

    /**
     * Sets the maximum number of days the teacher would like to teach in the week.
     * If zero or negative, no constraint is applied.
     *
     * @param maxTaughtDays The maximum number of taught days to set.
     */
    public void setMaxTaughtDays(int maxTaughtDays) {
        this.maxTaughtDays = maxTaughtDays;
    }

    /**
     * Gives the maximum number of days the teacher would like to teach in the week.
     * If zero or negative, no constraint is applied.
     *
     * @return The maximum number of taught days.
     */
    public int getMaxTaughtDays() {
        return maxTaughtDays;
    }

    /**
     * Sets the maximum number of gaps the teacher would like to have in the week.
     * If zero or negative, no constraint is applied.
     *
     * @param maxGaps The maximum number of gaps to set.
     */
    public void setMaxGaps(int maxGaps) {
        this.maxGaps = maxGaps;
    }

    /**
     * Gives the maximum number of gaps the teacher would like to have in the week.
     * If zero or negative, no constraint is applied.
     *
     * @return The maximum number of gaps.
     */
    public int getMaxGaps() {
        return maxGaps;
    }

    /**
     * Creates a duplicate of these teacher constraints for a new week.
     *
     * @param newWeek The week for the duplicated constraints.
     *
     * @return A duplicate of these teacher constraints for the new week.
     */
    public TeacherConstraints duplicateFor(CalendarWeek newWeek) {
        TeacherConstraints copy = new TeacherConstraints();
        copy.teacher = this.teacher;
        copy.week = newWeek;
        copy.availability = this.availability.duplicate();
        copy.maxTaughtDays = this.maxTaughtDays;
        copy.maxGaps = this.maxGaps;
        return copy;
    }

    /**
     * Checks whether the teacher is available for a given slot.
     *
     * @param day The day of the week for which to check availability.
     * @param slotIndex The index of the slot in the day.
     *
     * @return Whether the teacher is available for the given slot.
     */
    public boolean isAvailableFor(DayOfWeek day, int slotIndex) {
        DayAvailability dayAvailability = availability.get(day);
        Availability slotAvailability = dayAvailability.getAvailability(slotIndex);
        return slotAvailability != Availability.UNAVAILABLE;
    }

}
