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

package fr.univartois.cril.tablebay.repositories.teacher;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.univartois.cril.tablebay.entities.teacher.Teacher;
import fr.univartois.cril.tablebay.entities.teacher.TeacherConstraints;
import fr.univartois.cril.tablebay.entities.week.CalendarWeek;

/**
 * The TeacherConstraintsRepository is the repository for dealing with the persistence
 * of {@link TeacherConstraints} entities.
 *
 * @author Hugo Gibaszek
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public interface TeacherConstraintsRepository extends JpaRepository<TeacherConstraints, Long> {

    /**
     * Retrieves all teacher constraints for the given week.
     *
     * @param week The week to retrieve the constraints for.
     *
     * @return The teacher constraints applying to {@code week}.
     */
    List<TeacherConstraints> findByWeek(CalendarWeek week);

    /**
     * Retrieves the teacher constraints for the given week and teacher.
     *
     * @param week The week to retrieve the constraints for.
     * @param teacher The teacher to retrieve the constraints of.
     *
     * @return The teacher constraints applying to {@code week} for {@code teacher}, if
     *         any.
     */
    Optional<TeacherConstraints> findByWeekAndTeacher(CalendarWeek week, Teacher teacher);

}
