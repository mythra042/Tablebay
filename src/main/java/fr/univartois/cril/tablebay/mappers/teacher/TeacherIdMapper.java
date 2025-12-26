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

package fr.univartois.cril.tablebay.mappers.teacher;

import org.springframework.stereotype.Component;

import fr.univartois.cril.tablebay.entities.teacher.Teacher;
import fr.univartois.cril.tablebay.services.teacher.TeacherService;

/**
 * The TeacherIdMapper is the mapper class for mapping a {@link Teacher} to their
 * identifier and vice-versa.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Component
public class TeacherIdMapper {

    /**
     * The teacher service used to retrieve a teacher by their identifier.
     */
    private TeacherService teacherService;

    /**
     * Creates a new TeacherIdMapper.
     *
     * @param teacherService The teacher service used to retrieve a teacher by their
     *        identifier.
     */
    public TeacherIdMapper(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    /**
     * Maps an identifier to a {@link Teacher}.
     *
     * @param id The identifier to map.
     *
     * @return The teacher with the given identifier, or {@code null} if no teacher has
     *         the given identifier.
     */
    public Teacher fromId(long id) {
        return teacherService.findById(id).orElse(null);
    }

    /**
     * Maps a {@link Teacher} to their identifier.
     *
     * @param teacher The teacher to map.
     *
     * @return The identifier of the given teacher, or {@code -1} if the teacher is
     *         {@code null}.
     */
    public long toId(Teacher teacher) {
        if (teacher == null) {
            return -1;
        }
        return teacher.getId();
    }

}
