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

package fr.univartois.cril.tablebay.services.teacher;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import fr.univartois.cril.tablebay.entities.teacher.Teacher;
import fr.univartois.cril.tablebay.entities.teacher.TeacherConstraints;
import fr.univartois.cril.tablebay.entities.week.CalendarWeek;
import fr.univartois.cril.tablebay.repositories.teacher.TeacherConstraintsRepository;

/**
 * The TeacherConstraintsService is the service for dealing with
 * {@link TeacherConstraints} entities.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Service
public class TeacherConstraintsService {

    /**
     * The teacher constraints repository used to retrieve teacher constraints from the
     * database.
     */
    private final TeacherConstraintsRepository teacherConstraintsRepository;

    /**
     * Creates a new TeacherConstraintsService.
     *
     * @param teacherConstraintsRepository The teacher constraints repository used to
     *        retrieve teacher constraints from the database.
     */
    public TeacherConstraintsService(TeacherConstraintsRepository teacherConstraintsRepository) {
        this.teacherConstraintsRepository = teacherConstraintsRepository;
    }

    /**
     * Creates new teacher constraints in the database.
     *
     * @param teacherConstraints The teacher constraints to create.
     *
     * @return The created teacher constraints.
     */
    public TeacherConstraints create(TeacherConstraints teacherConstraints) {
        return teacherConstraintsRepository.save(teacherConstraints);
    }

    /**
     * Retrieves all teacher constraints from the database.
     *
     * @return The list of all teacher constraints.
     */
    public List<TeacherConstraints> findAll() {
        return teacherConstraintsRepository.findAll();
    }

    /**
     * Retrieves the teacher constraints for a given week.
     *
     * @param week The week to find the constraints for.
     *
     * @return The teacher constraints for the given week.
     */
    public List<TeacherConstraints> findByWeek(CalendarWeek week) {
        return teacherConstraintsRepository.findByWeek(week);
    }

    /**
     * Retrieves the teacher constraints for the given week and teacher.
     *
     * @param week The week to retrieve the constraints for.
     * @param teacher The teacher to retrieve the constraints of.
     *
     * @return The teacher constraints applying to week for teacher, if any.
     */
    public Optional<TeacherConstraints> findByWeekAndTeacher(CalendarWeek week, Teacher teacher) {
        return teacherConstraintsRepository.findByWeekAndTeacher(week, teacher);
    }

    /**
     * Checks whether a teacher is available on a slot of a particular day.
     *
     * @param teacher The teacher to check.
     * @param week The week for which the availability is checked.
     * @param day The day for which the availability is checked.
     * @param slot The slot for which the availability is checked.
     *
     * @return Whether the teacher is available on the slot.
     */
    public boolean isTeacherAvailable(Teacher teacher, CalendarWeek week, DayOfWeek day, int slot) {
        // Looking for the teacher constraints for the specified week.
        var constraints = findByWeekAndTeacher(week, teacher);
        if (constraints.isPresent()) {
            return constraints.get().isAvailableFor(day, slot);
        }

        // In case no constraint is set, the teacher is supposed available.
        return true;
    }

    /**
     * Deletes teacher constraints from the database.
     *
     * @param id The id of the teacher constraints to delete.
     *
     * @return Whether the deletion was successful.
     */
    public boolean delete(long id) {
        if (teacherConstraintsRepository.existsById(id)) {
            teacherConstraintsRepository.deleteById(id);
            return true;
        }

        return false;
    }

}
