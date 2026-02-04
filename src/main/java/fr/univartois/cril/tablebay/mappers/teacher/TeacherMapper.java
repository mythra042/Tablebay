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

import fr.univartois.cril.tablebay.dtos.teacher.CreateTeacherDTO;
import fr.univartois.cril.tablebay.dtos.teacher.TeacherDTO;
import fr.univartois.cril.tablebay.entities.teacher.Teacher;

/**
 * The TeacherMapper is the mapper interface mapping together {@link Teacher} instances
 * and {@link TeacherDTO} instances.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Mapper(componentModel = "spring")
public interface TeacherMapper {

    /**
     * Maps a {@link Teacher} entity to a {@link TeacherDTO}.
     *
     * @param teacher The {@link Teacher} entity to map.
     *
     * @return The mapped {@link TeacherDTO}.
     */
    TeacherDTO toDTO(Teacher teacher);

    /**
     * Maps a {@link TeacherDTO} to a {@link Teacher} entity.
     *
     * @param teacherDTO The {@link TeacherDTO} to map.
     *
     * @return The mapped {@link Teacher} entity.
     */
    Teacher fromDTO(TeacherDTO teacherDTO);

    /**
     * Maps a {@link CreateTeacherDTO} to a {@link Teacher} entity.
     *
     * @param createTeacherDTO The {@link CreateTeacherDTO} to map.
     *
     * @return The mapped {@link Teacher} entity.
     */
    @Mapping(target = "id", ignore = true)
    Teacher fromCreateDTO(CreateTeacherDTO createTeacherDTO);

}
