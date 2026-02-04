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

package fr.univartois.cril.tablebay.dtos.course;

import fr.univartois.cril.tablebay.entities.course.CourseType;
import fr.univartois.cril.tablebay.entities.course.StudentGroup;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * The CreateStudentGroupDTO is a data transfer object for the {@link StudentGroup}
 * entity.
 * This DTO is exclusively used to create new groups.
 *
 * @param name The name of the student group.
 * @param size The size of the student group (in number of students).
 * @param courseType The type of courses attended by the student group.
 * @param parent The identifier of the parent group of the student group (if any).
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public record CreateStudentGroupDTO(

        @NotBlank String name,

        @Positive int size,

        @NotNull CourseType courseType,

        Long parent) {

    // Nothing to do: no additional logic required.

}
