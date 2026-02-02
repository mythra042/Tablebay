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

/**
 * The Availability enumeration represents the availability status of a time slot in the
 * timetabling application.
 *
 * @autor Romain Wallon
 *
 * @version 0.1.0
 */
public enum Availability {

    /**
     * The availability value specifying that the slot is available.
     */
    AVAILABLE,

    /**
     * The availability value specifying that the slot may be made available if necessary.
     */
    AVAILABLE_IF_NECCESSARY,

    /**
     * The availability value specifying that the slot is unavailable, but may be made
     * available if necessary.
     */
    UNAVAILABLE_UNLESS_NECCESSARY,

    /**
     * The availability value specifying that the slot is unavailable.
     */
    UNAVAILABLE;

    /**
     * Gives the most constrained availability between {@code this} and {@code other}.
     *
     * @param other The other availability to compare this one with.
     *
     * @return The most constrained availability.
     */
    public Availability or(Availability other) {
        if (this.compareTo(other) < 0) {
            return other;
        }
        return this;
    }

}
