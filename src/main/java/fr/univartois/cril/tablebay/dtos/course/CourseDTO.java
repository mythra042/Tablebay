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

import fr.univartois.cril.tablebay.entities.course.Course;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * The CourseDTO is the data transfer object for the {@link Course} entity.
 *
 * @param id The unique identifier of the course (if set).
 * @param name The name of the course.
 * @param totalHours The total number of hours for the course.
 * @param leaderId The identifier of the teacher responsible for the course.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public record CourseDTO(

        @PositiveOrZero long id,

        @NotBlank String name,

        @Positive int totalHours,

        long leaderId) {

    // Nothing to do: no additional logic required.

}
