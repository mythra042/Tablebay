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

package fr.univartois.cril.tablebay.repositories.week;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.univartois.cril.tablebay.entities.week.CalendarWeek;

/**
 * The CalendarWeekRepository is the repository for dealing with the persistence of
 * {@link CalendarWeek} entities.
 *
 * @author Hugo Gibaszek
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public interface CalendarWeekRepository extends JpaRepository<CalendarWeek, Long> {

    /**
     * Retrieves the week starting at the given date.
     *
     * @param startDate The date of the first day of the week.
     *
     * @return The week starting on {@code startDate}.
     */
    Optional<CalendarWeek> findByStartDate(LocalDate startDate);

    /**
     * Retrieves all the the weeks starting after the given date.
     *
     * @param startDate The date after which the weeks should start.
     *
     * @return The weeks starting after {@code startDate}.
     */
    List<CalendarWeek> findByStartDateAfter(LocalDate startDate);

    /**
     * Retrieves all the the weeks starting between the given dates.
     *
     * @param startDate The date after which the weeks should start.
     * @param endDate The date before which the weeks should start.
     *
     * @return The weeks starting between {@code startDate} and {@code endDate}.
     */
    List<CalendarWeek> findByStartDateBetween(LocalDate startDate, LocalDate endDate);

}
