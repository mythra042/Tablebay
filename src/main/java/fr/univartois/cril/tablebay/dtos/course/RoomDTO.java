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

import java.util.List;

import fr.univartois.cril.tablebay.entities.course.CourseType;
import fr.univartois.cril.tablebay.entities.course.Room;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

/**
 * The RoomDTO is the data transfer object for the {@link Room} entity.
 * This DTO is used to update existing rooms, or as a response to the user.
 *
 * @param id The unique identifier of the room.
 * @param name The name of the room.
 * @param capacity The capacity of the room (in number of students).
 * @param compatibleCourseTypes The list of course types that can be held in this room.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public record RoomDTO(

        @Positive long id,

        @NotBlank String name,

        @Positive int capacity,

        @NotEmpty List<CourseType> compatibleCourseTypes) {

    // Nothing to do: no additional logic required.

}
