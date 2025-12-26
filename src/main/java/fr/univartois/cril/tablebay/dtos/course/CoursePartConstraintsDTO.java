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

import java.util.List;

import fr.univartois.cril.tablebay.entities.course.CoursePartConstraints;
import fr.univartois.cril.tablebay.entities.week.WeekAvailability;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * The CoursePartConstraintsDTO is the data transfer object for the
 * {@link CoursePartConstraints} entity.
 *
 * @param id The unique identifier of the course part constraints (if set).
 * @param coursePartId The identifier of the course part the constraints apply to.
 * @param weekId The identifier of the week the constraints apply to.
 * @param availability The availability of the course part during the week.
 * @param nbSlots The number of slots to schedule for the course part in the week.
 * @param ordering The ordering of the course part within the course for the week.
 * @param parallel Whether the course part must be scheduled in parallel with the other
 *        groups.
 * @param compatibleRoomIds The identifiers of the rooms in which the course part can be
 *        scheduled.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public record CoursePartConstraintsDTO(

        @PositiveOrZero long id,

        @Positive long coursePartId,

        @Positive long weekId,

        @NotNull WeekAvailability availability,

        @PositiveOrZero int nbSlots,

        int ordering,

        boolean parallel,

        @NotNull List<Integer> compatibleRoomIds) {

    // Nothing to do: no additional logic required.

}
