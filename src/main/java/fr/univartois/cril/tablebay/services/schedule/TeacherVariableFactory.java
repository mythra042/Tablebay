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

package fr.univartois.cril.tablebay.services.schedule;

import java.time.DayOfWeek;
import java.util.List;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.variables.IntVar;
import org.springframework.stereotype.Component;

import fr.univartois.cril.tablebay.entities.course.CoursePartConstraints;
import fr.univartois.cril.tablebay.entities.teacher.Teacher;
import fr.univartois.cril.tablebay.entities.week.CalendarWeek;
import fr.univartois.cril.tablebay.services.course.CoursePartConstraintsService;
import fr.univartois.cril.tablebay.services.teacher.TeacherConstraintsService;

/**
 * The TeacherVariableFactory is the component responsible for creating the variables used
 * in the constraint programming model for scheduling courses taught by teachers in a
 * particular week.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Component
public class TeacherVariableFactory extends AbstractVariableFactory<Teacher, IntVar> {

    /**
     * Creates a new TeacherVariableFactory.
     *
     * @param teacherConstraintsService The service for accessing teacher constraints.
     * @param coursePartConstraintsService The service for accessing course part
     *        constraints.
     */
    public TeacherVariableFactory(TeacherConstraintsService teacherConstraintsService,
            CoursePartConstraintsService coursePartConstraintsService) {
        super(teacherConstraintsService, coursePartConstraintsService);
    }

    /*
     * (non-Javadoc)
     *
     * @see
     * fr.univartois.cril.tablebay.services.schedule.AbstractVariableFactory#getEntity(fr.
     * univartois.cril.tablebay.entities.course.CoursePartConstraints)
     */
    @Override
    protected Teacher getEntity(CoursePartConstraints constraints) {
        return constraints.getTeacher();
    }

    /*
     * (non-Javadoc)
     *
     * @see fr.univartois.cril.tablebay.services.schedule.AbstractVariableFactory#
     * createVariableArray(int)
     */
    @Override
    protected IntVar[] createVariableArray(int slotsPerDay) {
        return new IntVar[slotsPerDay];
    }

    /*
     * (non-Javadoc)
     *
     * @see fr.univartois.cril.tablebay.services.schedule.AbstractVariableFactory#
     * createVariableForSlot(org.chocosolver.solver.Model, java.lang.Object,
     * fr.univartois.cril.tablebay.entities.week.CalendarWeek, java.time.DayOfWeek, int,
     * java.util.List)
     */
    @Override
    protected IntVar createVariableForSlot(Model model, Teacher teacher,
            CalendarWeek week, DayOfWeek day, int slot, List<CoursePartConstraints> constraints) {
        if ((!week.isAvailableFor(day, slot))
                || (!teacherConstraintsService.isTeacherAvailable(teacher, week, day, slot))) {
            // If the slot or the teacher is unavailable, no course can be scheduled.
            return model.intVar(0);
        }

        // Filtering courses that are available on the given slot.
        var possibleCourses = constraints.stream()
                .filter(c -> c.getTeacher().equals(teacher))
                .filter(c -> c.isAvailableFor(day, slot))
                .toList();

        // Creating the variables for the course.
        int[] courseDomain = createCourseDomain(possibleCourses);
        return model.intVar(courseDomain);
    }

}
