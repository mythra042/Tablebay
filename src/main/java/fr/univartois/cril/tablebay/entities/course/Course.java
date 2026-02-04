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

package fr.univartois.cril.tablebay.entities.course;

import fr.univartois.cril.tablebay.entities.teacher.Teacher;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * The Course represents a course that students can attend.
 * It represents the overall structure of a course, but not the lessons themselves, which
 * are handled by the {@link CoursePart} entities associated with it.
 *
 * @author Hugo Gibaszek
 * @author Jonathan Patyk
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Entity
public class Course {

    /**
     * The unique identifier of this course.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of this course.
     */
    private String name;

    /**
     * The total number of hours for this course.
     */
    private int totalHours;

    /**
     * The teacher responsible for this course.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    private Teacher leader;

    /**
     * Sets the unique identifier of this course.
     *
     * @param id The unique identifier to set.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gives the unique identifier of this course.
     *
     * @return The unique identifier of this course.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the name of this course.
     *
     * @param name The name to set.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gives the name of this course.
     *
     * @return The name of this course.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the total number of hours for this course.
     *
     * @param totalHours The total number of hours to set.
     */
    public void setTotalHours(int totalHours) {
        this.totalHours = totalHours;
    }

    /**
     * Gives the total number of hours for this course.
     *
     * @return The total number of hours for this course.
     */
    public int getTotalHours() {
        return totalHours;
    }

    /**
     * Sets the teacher responsible for this course.
     *
     * @param leader The teacher to set as the leader.
     */
    public void setLeader(Teacher leader) {
        this.leader = leader;
    }

    /**
     * Gives the teacher responsible for this course.
     *
     * @return The teacher who is the leader of this course.
     */
    public Teacher getLeader() {
        return leader;
    }

    /*
     * (non-Javadoc)
     *
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return name;
    }

}
