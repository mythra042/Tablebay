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

package fr.univartois.cril.tablebay.mappers.teacher;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import fr.univartois.cril.tablebay.dtos.teacher.TeacherConstraintsDTO;
import fr.univartois.cril.tablebay.entities.teacher.TeacherConstraints;
import fr.univartois.cril.tablebay.mappers.week.CalendarWeekIdMapper;

/**
 * The TeacherConstraintsMapper is the mapper interface mapping together
 * {@link TeacherConstraints} instances and {@link TeacherConstraintsDTO} instances.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Mapper(componentModel = "spring", uses = CalendarWeekIdMapper.class)
public interface TeacherConstraintsMapper {

    /**
     * Maps a {@link TeacherConstraints} entity to a {@link TeacherConstraintsDTO}.
     *
     * @param constraints The {@link TeacherConstraints} entity to map.
     *
     * @return The mapped {@link TeacherConstraintsDTO}.
     */
    @Mapping(target = "weekId", source = "week")
    TeacherConstraintsDTO toDTO(TeacherConstraints constraints);

    /**
     * Maps a {@link TeacherConstraintsDTO} to a {@link TeacherConstraints} entity.
     *
     * @param constraints The {@link TeacherConstraintsDTO} to map.
     *
     * @return The mapped {@link TeacherConstraints} entity.
     */
    @Mapping(target = "teacher", ignore = true)
    @Mapping(target = "duplicateFor", ignore = true)
    @Mapping(target = "week", source = "weekId")
    TeacherConstraints fromDTO(TeacherConstraintsDTO constraints);

}
