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

package fr.univartois.cril.tablebay.mappers.week;

import org.mapstruct.Mapper;

import fr.univartois.cril.tablebay.dtos.week.CalendarWeekDTO;
import fr.univartois.cril.tablebay.entities.week.CalendarWeek;

/**
 * The CalendarWeekMapper is the mapper interface mapping together {@link CalendarWeek}
 * instances and {@link CalendarWeekDTO} instances.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Mapper(componentModel = "spring")
public interface CalendarWeekMapper {

    /**
     * Maps a {@link CalendarWeek} entity to a {@link CalendarWeekDTO}.
     *
     * @param week The {@link CalendarWeek} entity to map.
     *
     * @return The mapped {@link CalendarWeekDTO}.
     */
    CalendarWeekDTO toDTO(CalendarWeek week);

    /**
     * Maps a {@link CalendarWeekDTO} to a {@link CalendarWeek} entity.
     *
     * @param weekDTO The {@link CalendarWeekDTO} to map.
     *
     * @return The mapped {@link CalendarWeek} entity.
     */
    CalendarWeek fromDTO(CalendarWeekDTO weekDTO);

}
