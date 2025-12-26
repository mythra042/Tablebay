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

package fr.univartois.cril.tablebay.mappers.week;

import org.springframework.stereotype.Component;

import fr.univartois.cril.tablebay.entities.week.CalendarWeek;
import fr.univartois.cril.tablebay.services.week.CalendarWeekService;

/**
 * The CalendarWeekIdMapper is the mapper class for mapping a {@link CalendarWeek} to its
 * identifier and vice-versa.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Component
public class CalendarWeekIdMapper {

    /**
     * The calendar week service used to retrieve a week by its identifier.
     */
    private CalendarWeekService calendarWeekService;

    /**
     * Creates a new CalendarWeekIdMapper.
     *
     * @param calendarWeekService The calendar week service used to retrieve a
     *        week by its identifier.
     */
    public CalendarWeekIdMapper(CalendarWeekService calendarWeekService) {
        this.calendarWeekService = calendarWeekService;
    }

    /**
     * Maps an identifier to a {@link CalendarWeek}.
     *
     * @param id The identifier to map.
     *
     * @return The calendar week with the given identifier, or {@code null} if no week
     *         has the given identifier.
     */
    public CalendarWeek fromId(long id) {
        return calendarWeekService.findById(id).orElse(null);
    }

    /**
     * Maps a {@link CalendarWeek} to its identifier.
     *
     * @param week The week to map.
     *
     * @return The identifier of the given week, or {@code -1} if the week is
     *         {@code null}.
     */
    public long toId(CalendarWeek week) {
        if (week == null) {
            return -1;
        }
        return week.getId();
    }

}
