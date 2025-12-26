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

package fr.univartois.cril.tablebay.mappers.course;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import fr.univartois.cril.tablebay.dtos.course.CoursePartConstraintsDTO;
import fr.univartois.cril.tablebay.entities.course.CoursePartConstraints;
import fr.univartois.cril.tablebay.mappers.week.CalendarWeekIdMapper;

/**
 * The CoursePartConstraintsMapper is the mapper interface mapping together
 * {@link CoursePartConstraints} instances and {@link CoursePartConstraintsDTO} instances.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Mapper(componentModel = "spring", uses = { CoursePartIdMapper.class, CalendarWeekIdMapper.class, RoomIdMapper.class })
public interface CoursePartConstraintsMapper {

    /**
     * Maps a {@link CoursePartConstraints} entity to a {@link CoursePartConstraintsDTO}.
     *
     * @param constraints The {@link CoursePartConstraints} entity to map.
     *
     * @return The mapped {@link CoursePartConstraintsDTO}.
     */
    @Mapping(target = "parallel", ignore = true)
    @Mapping(target = "coursePartId", source = "coursePart")
    @Mapping(target = "weekId", source = "week")
    @Mapping(target = "compatibleRoomIds", source = "compatibleRooms")
    CoursePartConstraintsDTO toDTO(CoursePartConstraints constraints);

    /**
     * Maps a {@link CoursePartConstraintsDTO} to a {@link CoursePartConstraints} entity.
     *
     * @param constraints The {@link CoursePartConstraintsDTO} to map.
     *
     * @return The mapped {@link CoursePartConstraints} entity.
     */
    @Mapping(target = "parallelParts", ignore = true)
    @Mapping(target = "duplicateFor", ignore = true)
    @Mapping(target = "coursePart", source = "coursePartId")
    @Mapping(target = "week", source = "weekId")
    @Mapping(target = "compatibleRooms", source = "compatibleRoomIds")
    CoursePartConstraints fromDTO(CoursePartConstraintsDTO constraints);

}
