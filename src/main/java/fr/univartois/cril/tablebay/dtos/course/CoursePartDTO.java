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

package fr.univartois.cril.tablebay.dtos.course;

import fr.univartois.cril.tablebay.entities.course.CoursePart;
import fr.univartois.cril.tablebay.entities.course.CourseType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * The CoursePartDTO is the data transfer object for the {@link CoursePart} entity.
 *
 * @param id The unique identifier of the course part (if set).
 * @param courseId The identifier of the course to which the part belongs.
 * @param type The type of the course part.
 * @param teacherId The identifier of the teacher teaching the course part.
 * @param groupId The identifier of the student group attending the course part.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public record CoursePartDTO(

        @PositiveOrZero long id,

        @PositiveOrZero long courseId,

        @NotNull CourseType type,

        long teacherId,

        @PositiveOrZero long groupId) {

    // Nothing to do: no additional logic required.

}
