/**
 * TableBay - Constraint Programming Base Time Table Generator.
 * Copyright (c) 2024 - Univ Artois & CNRS.
 * All rights reserved.
 *
 * This library is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library.
 * If not, see {@link http://www.gnu.org/licenses}.
 */

package fr.univartois.cril.tablebay.model.slots;

/**
 * Enumeration of the availability for a slot in the time table.
 *
 * @autor Romain Wallon
 *
 * @version 0.1.0
 */
public enum Availability {

	/**
	 * The Availability value specifying that the slot is available.
	 */
	AVAILABLE,

	/**
	 * The Availability value specifying that the slot may be made available.
	 */
	AVAILABLE_IF_NECCESSARY,
	
	/**
	 * The Availability value specifying that the slot is unavailable unless it is necessary.
     */
	UNAVAILABLE_UNLESS_NECCESSARY,
	
	/**
	 * The Availability value specifying that the slot is unavailable.
	 */
	UNAVAILABLE;
	
	/**
	 * Gives the most constrained availability between this and {@code other}.
	 *
	 * @param other the other availability to compare with.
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
