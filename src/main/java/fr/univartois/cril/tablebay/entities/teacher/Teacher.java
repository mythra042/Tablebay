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

package fr.univartois.cril.tablebay.entities.teacher;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * The Teacher represents a teacher in the timetabling system, who is assigned courses to
 * teach.
 *
 * @author Hugo Gibaszek
 * @author Jonathan Patyk
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Entity
public class Teacher {

    /**
     * The unique identifier of this teacher.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The first name of this teacher.
     */
    @Column(name = "firstname", nullable = false)
    private String firstName;

    /**
     * The last name of this teacher.
     */
    @Column(name = "lastname", nullable = false)
    private String lastName;

    /**
     * The email address of this teacher.
     */
    @Column(unique = true, nullable = false)
    private String email;

    /**
     * Sets the unique identifier of this teacher.
     *
     * @param id The unique identifier to set.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gives the unique identifier of this teacher.
     *
     * @return The unique identifier of this teacher.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the first name of this teacher.
     *
     * @param firstName The first name to set.
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Gives the first name of this teacher.
     *
     * @return The first name of this teacher.
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Sets the last name of this teacher.
     *
     * @param lastName The last name to set.
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Gives the last name of this teacher.
     *
     * @return The last name of this teacher.
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Sets the email address of this teacher.
     *
     * @param email The email address to set.
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Gives the email address of this teacher.
     *
     * @return The email address of this teacher.
     */
    public String getEmail() {
        return email;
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

        if (obj instanceof Teacher other) {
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
        return firstName + " " + lastName;
    }

}
