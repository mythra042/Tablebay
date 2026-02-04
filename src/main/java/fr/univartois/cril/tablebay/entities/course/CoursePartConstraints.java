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

package fr.univartois.cril.tablebay.entities.course;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.List;

import fr.univartois.cril.tablebay.entities.teacher.Teacher;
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
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;

/**
 * The CoursePartConstraints gathers all the constraints of a course part for a specific
 * week.
 *
 * @author Hugo Gibaszek
 * @author Jonathan Patyk
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Entity
public class CoursePartConstraints {

    /**
     * The unique identifier of these course part constraints.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The course part these constraints belong to.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    private CoursePart coursePart;

    /**
     * The week these constraints apply to.
     */
    @ManyToOne
    private CalendarWeek week;

    /**
     * The availability of the course part during the week.
     */
    @Embedded
    private WeekAvailability availability;

    /**
     * The number of slots to schedule for the course part in the week.
     */
    private int nbSlots;

    /**
     * The ordering of the course part within the course for the week.
     */
    private int ordering;

    /**
     * The course parts to schedule in parallel with the course part.
     */
    @ManyToMany(fetch = FetchType.EAGER)
    private List<CoursePartConstraints> parallelParts = new ArrayList<>();

    /**
     * The rooms in which the course part can be scheduled.
     */
    @ManyToMany(fetch = FetchType.EAGER)
    private List<Room> compatibleRooms = new ArrayList<>();

    /**
     * Sets the unique identifier of these course part constraints.
     *
     * @param id The unique identifier to set.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gives the unique identifier of these course part constraints.
     *
     * @return The unique identifier of these course part constraints.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the course part these constraints belong to.
     *
     * @param coursePart The course part to set.
     */
    public void setCoursePart(CoursePart coursePart) {
        this.coursePart = coursePart;
    }

    /**
     * Gives the course part these constraints belong to.
     *
     * @return Theses constraints' course part.
     */
    public CoursePart getCoursePart() {
        return coursePart;
    }

    /**
     * Gives the teacher that teaches the associated course part.
     *
     * @return The teacher of the course part.
     *
     * @see CoursePart#getTeacher()
     */
    public Teacher getTeacher() {
        return coursePart.getTeacher();
    }

    /**
     * Gives the student group that attends the associated course part.
     *
     * @return The student group of the course part.
     *
     * @see CoursePart#getGroup()
     */
    public StudentGroup getGroup() {
        return coursePart.getGroup();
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
     * @return The week of these constraints.
     */
    public CalendarWeek getWeek() {
        return week;
    }

    /**
     * Sets the availability of the course part during the week.
     *
     * @param availability The availability to set.
     */
    public void setAvailability(WeekAvailability availability) {
        this.availability = availability;
    }

    /**
     * Gives the availability of the course part during the week.
     *
     * @return The availability of the course part.
     */
    public WeekAvailability getAvailability() {
        return availability;
    }

    /**
     * Sets the number of slots to schedule for the course part in the week.
     *
     * @param nbSlots The number of slots to set.
     */
    public void setNbSlots(int nbSlots) {
        this.nbSlots = nbSlots;
    }

    /**
     * Sets the number of slots to schedule for the course part in the week.
     *
     * @return The number of slots to schedule.
     */
    public int getNbSlots() {
        return nbSlots;
    }

    /**
     * Sets the ordering of the course part within the course for the week.
     *
     * @param ordering The ordering to set.
     */
    public void setOrdering(int ordering) {
        this.ordering = ordering;
    }

    /**
     * Gives the ordering of the course part within the course for the week.
     *
     * @return The ordering of the course part.
     */
    public int getOrdering() {
        return ordering;
    }

    /**
     * Sets the course parts to schedule in parallel with the course part.
     *
     * @param parallelParts The parallel course parts to set.
     */
    public void setParallelParts(List<CoursePartConstraints> parallelParts) {
        this.parallelParts = parallelParts;
    }

    /**
     * Adds a course part to the list of course parts to schedule in parallel with the
     * course part.
     *
     * @param other The course part to add.
     */
    public void addParallelPart(CoursePartConstraints other) {
        if (!this.parallelParts.contains(other)) {
            this.parallelParts.add(other);
        }
    }

    /**
     * Removes a course part from the list of course parts to schedule in parallel with
     * the course part.
     *
     * @param other The course part to remove.
     */
    public void removeParallelPart(CoursePartConstraints other) {
        this.parallelParts.remove(other);
    }

    /**
     * Gives the course parts to schedule in parallel with the course part.
     *
     * @return The parallel course parts.
     */
    public List<CoursePartConstraints> getParallelParts() {
        return parallelParts;
    }

    /**
     * Gives the rooms in which the course part can be scheduled.
     *
     * @return The compatible rooms for the course part.
     */
    public List<Room> getCompatibleRooms() {
        return compatibleRooms;
    }

    /**
     * Adds a room to the list of compatible rooms for the course part.
     *
     * @param room The room to add.
     */
    public void addCompatibleRoom(Room room) {
        if (!this.compatibleRooms.contains(room)) {
            this.compatibleRooms.add(room);
        }
    }

    /**
     * Removes a room from the list of compatible rooms for the course part.
     *
     * @param room The room to remove.
     */
    public void removeCompatibleRoom(Room room) {
        this.compatibleRooms.remove(room);
    }

    /**
     * Sets the rooms in which the course part can be scheduled.
     *
     * @param compatibleRooms The compatible rooms to set.
     */
    public void setCompatibleRooms(List<Room> compatibleRooms) {
        this.compatibleRooms = compatibleRooms;
    }

    /**
     * Creates a duplicate of these course part constraints for a new week.
     *
     * @param newWeek The week for the duplicated constraints.
     *
     * @return A duplicate of these course part constraints for the new week.
     */
    public CoursePartConstraints duplicateFor(CalendarWeek newWeek) {
        CoursePartConstraints copy = new CoursePartConstraints();
        copy.coursePart = this.coursePart;
        copy.week = newWeek;
        copy.availability = this.availability.duplicate();
        copy.nbSlots = this.nbSlots;
        copy.ordering = this.ordering;
        copy.parallelParts = new ArrayList<>(this.parallelParts);
        copy.compatibleRooms = new ArrayList<>(this.compatibleRooms);
        return copy;
    }

    /**
     * Checks whether the course part is available for a given slot.
     *
     * @param day The day of the week for which to check availability.
     * @param slotIndex The index of the slot in the day.
     *
     * @return Whether the course part is available for the given slot.
     */
    public boolean isAvailableFor(DayOfWeek day, int slotIndex) {
        DayAvailability dayAvailability = availability.get(day);
        Availability slotAvailability = dayAvailability.getAvailability(slotIndex);
        return slotAvailability != Availability.UNAVAILABLE;
    }

}
