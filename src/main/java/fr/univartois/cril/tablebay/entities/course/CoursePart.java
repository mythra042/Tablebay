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

import fr.univartois.cril.tablebay.entities.teacher.Teacher;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/**
 * The CoursePart represents a part of a course, such as a lecture, a tutorial or a
 * practical session.
 * A course part is associated with a specific course, the teacher who teaches it, and the
 * student group attending it.
 *
 * @author Hugo Gibaszek
 * @author Jonathan Patyk
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Entity
public class CoursePart {

    /**
     * The unique identifier of this course part.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The course to which this part belongs.
     */
    @ManyToOne
    private Course course;

    /**
     * The type of this course part (e.g., lecture, tutorial, practical).
     */
    @Enumerated(EnumType.STRING)
    private CourseType type;

    /**
     * The teacher who teaches this course part.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    private Teacher teacher;

    /**
     * The student group attending this course part.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    private StudentGroup group;

    /**
     * Sets the unique identifier of this course part.
     *
     * @param id The unique identifier to set.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gives the unique identifier of this course part.
     *
     * @return The unique identifier of this course part.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the course to which this part belongs.
     *
     * @param course The course to set.
     */
    public void setCourse(Course course) {
        this.course = course;
    }

    /**
     * Gives the course to which this part belongs.
     *
     * @return The course of this part.
     */
    public Course getCourse() {
        return course;
    }

    /**
     * Sets the type of this course part.
     *
     * @param type The type to set.
     */
    public void setType(CourseType type) {
        this.type = type;
    }

    /**
     * Gives the type of this course part.
     *
     * @return The type of this course part.
     */
    public CourseType getType() {
        return type;
    }

    /**
     * Sets the teacher who teaches this course part.
     *
     * @param teacher The teacher to set.
     */
    public void setTeacher(Teacher teacher) {
        this.teacher = teacher;
    }

    /**
     * Gives the teacher who teaches this course part.
     *
     * @return The teacher of this course part.
     */
    public Teacher getTeacher() {
        return teacher;
    }

    /**
     * Sets the student group attending this course part.
     *
     * @param group The student group to set.
     */
    public void setGroup(StudentGroup group) {
        this.group = group;
    }

    /**
     * Gives the student group attending this course part.
     *
     * @return The student group of this course part.
     */
    public StudentGroup getGroup() {
        return group;
    }

    /*
     * (non-Javadoc)
     *
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return String.format("%s (%s) - %s", course, type, group);
    }

}
