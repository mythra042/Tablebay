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

package fr.univartois.cril.tablebay.repositories.course;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.univartois.cril.tablebay.entities.course.CoursePartConstraints;
import fr.univartois.cril.tablebay.entities.week.CalendarWeek;

/**
 * The CoursePartConstraintsRepository is the repository for dealing with the persistence
 * of {@link CoursePartConstraints} entities.
 *
 * @author Hugo Gibaszek
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public interface CoursePartConstraintsRepository extends JpaRepository<CoursePartConstraints, Long> {

    /**
     * Retrieves all course part constraints for the given week.
     *
     * @param week The week to retrieve the constraints for.
     *
     * @return The course part constraints applying to {@code week}.
     */
    List<CoursePartConstraints> findByWeek(CalendarWeek week);

}
