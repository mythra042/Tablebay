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

package fr.univartois.cril.tablebay.dtos.teacher;

import fr.univartois.cril.tablebay.entities.teacher.Teacher;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

/**
 * The TeacherDTO is a data transfer object for the {@link Teacher} entity.
 * This DTO is used as a response when retrieving teacher data.
 *
 * @param id The unique identifier of the teacher.
 * @param firstName The first name of the teacher.
 * @param lastName The last name of the teacher.
 * @param email The e-mail address of the teacher.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public record TeacherDTO(

        @Positive long id,

        @NotBlank String firstName,

        @NotBlank String lastName,

        @Email String email) {

    // Nothing to do: no additional logic required.

}
