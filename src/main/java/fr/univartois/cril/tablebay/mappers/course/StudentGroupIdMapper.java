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

package fr.univartois.cril.tablebay.mappers.course;

import org.springframework.stereotype.Component;

import fr.univartois.cril.tablebay.entities.course.StudentGroup;
import fr.univartois.cril.tablebay.services.course.StudentGroupService;

/**
 * The StudentGroupIdMapper is the mapper class for mapping a {@link StudentGroup} to its
 * identifier and vice-versa.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Component
public class StudentGroupIdMapper {

    /**
     * The student group service used to retrieve a student group by its identifier.
     */
    private StudentGroupService studentGroupService;

    /**
     * Creates a new StudentGroupIdMapper.
     *
     * @param studentGroupService The student group service used to retrieve a
     *        student group by its identifier.
     */
    public StudentGroupIdMapper(StudentGroupService studentGroupService) {
        this.studentGroupService = studentGroupService;
    }

    /**
     * Maps an identifier to a {@link StudentGroup}.
     *
     * @param id The identifier to map.
     *
     * @return The student group with the given identifier, or {@code null} if no student
     *         group has the given identifier.
     */
    public StudentGroup fromId(long id) {
        return studentGroupService.findById(id).orElse(null);
    }

    /**
     * Maps a {@link StudentGroup} to its identifier.
     *
     * @param studentGroup The student group to map.
     *
     * @return The identifier of the given student group, or {@code -1} if the student
     *         group is {@code null}.
     */
    public long toId(StudentGroup studentGroup) {
        if (studentGroup == null) {
            return -1;
        }
        return studentGroup.getId();
    }

}
