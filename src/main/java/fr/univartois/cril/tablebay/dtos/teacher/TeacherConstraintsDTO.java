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

import fr.univartois.cril.tablebay.entities.teacher.TeacherConstraints;
import fr.univartois.cril.tablebay.entities.week.WeekAvailability;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * The TeacherConstraintsDTO is the data transfer object for the
 * {@link TeacherConstraints} entity.
 *
 * @param id The unique identifier of the teacher constraints (if set).
 * @param weekId The identifier of the week the constraints apply to.
 * @param availability The availability of the teacher during the week.
 * @param maxTaughtDays The maximum number of days the teacher can teach during the week.
 *        If zero, no constraint is applied.
 * @param maxGaps The maximum number of gaps the teacher can have during the week.
 *        If zero, no constraint is applied.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public record TeacherConstraintsDTO(

        @PositiveOrZero long id,

        @Positive long weekId,

        @NotNull WeekAvailability availability,

        @PositiveOrZero int maxTaughtDays,

        @PositiveOrZero int maxGaps) {

    // Nothing to do: no additional logic required.

}
