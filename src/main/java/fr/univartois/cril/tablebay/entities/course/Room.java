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

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * The Room entity represents a room where courses can be held.
 *
 * @author Hugo Gibaszek
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Entity
public class Room {

    /**
     * The unique identifier of the room.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of the room.
     */
    @Column(nullable = false, unique = true)
    private String name;

    /**
     * The capacity of the room (in number of students).
     */
    private int capacity;

    /**
     * The set of course types compatible with this room.
     */
    @Enumerated(EnumType.STRING)
    @ElementCollection(targetClass = CourseType.class)
    private Set<CourseType> compatibleCourseTypes = EnumSet.noneOf(CourseType.class);

    /**
     * Sets the unique identifier of this room.
     *
     * @param id The unique identifier to set.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gives the unique identifier of this room.
     *
     * @return The unique identifier of this room.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the name of this room.
     *
     * @param name The name to set.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gives the name of this room.
     *
     * @return The name of this room.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the capacity of this room (in number of students).
     *
     * @param capacity The capacity to set.
     */
    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    /**
     * Gives the capacity of this room (in number of students).
     *
     * @return The capacity of this room.
     */
    public int getCapacity() {
        return capacity;
    }

    /**
     * Sets the set of course types compatible with this room.
     *
     * @param compatibleCourseTypes The set of compatible course types to set.
     */
    public void setCompatibleCourseTypes(Set<CourseType> compatibleCourseTypes) {
        this.compatibleCourseTypes = compatibleCourseTypes;
    }

    /**
     * Adds a course type to the set of compatible course types for this room.
     *
     * @param courseType The course type to add.
     */
    public void addCompatibleCourseType(CourseType courseType) {
        this.compatibleCourseTypes.add(courseType);
    }

    /**
     * Removes a course type from the set of compatible course types for this room.
     *
     * @param courseType The course type to remove.
     */
    public void removeCompatibleCourseType(CourseType courseType) {
        this.compatibleCourseTypes.remove(courseType);
    }

    /**
     * Gives the set of course types compatible with this room.
     *
     * @return The set of compatible course types.
     */
    public Set<CourseType> getCompatibleCourseTypes() {
        return compatibleCourseTypes;
    }

    /*
     * (non-Javadoc)
     *
     * @see java.lang.Object#hashCode()
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /*
     * (non-Javadoc)
     *
     * @see java.lang.Object#equals(java.lang.Object)
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj instanceof Room other) {
            return Objects.equals(id, other.id);
        }

        return false;
    }

    /*
     * (non-Javadoc)
     *
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return String.format("Room %s (max %d students)", name, capacity);
    }

}
