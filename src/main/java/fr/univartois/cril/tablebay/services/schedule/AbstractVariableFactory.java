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
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.chocosolver.solver.Model;

import fr.univartois.cril.tablebay.entities.course.CoursePartConstraints;
import fr.univartois.cril.tablebay.entities.week.CalendarWeek;
import fr.univartois.cril.tablebay.services.course.CoursePartConstraintsService;
import fr.univartois.cril.tablebay.services.teacher.TeacherConstraintsService;

/**
 * The AbstractVariableFactory is the parent class of the components that are responsible
 * for creating the variables used in the constraint programming model for scheduling
 * the courses from a certain entity point of view in a particular week.
 *
 * @param <E> The entity for which courses are scheduled.
 * @param <V> The type of the created variables for a slot.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public abstract class AbstractVariableFactory<E, V> {

    /**
     * The service for accessing teacher constraints.
     */
    protected final TeacherConstraintsService teacherConstraintsService;

    /**
     * The service for accessing course part constraints.
     */
    protected final CoursePartConstraintsService coursePartConstraintsService;

    /**
     * Creates a new AbstractVariableFactory.
     *
     * @param teacherConstraintsService The service for accessing teacher constraints.
     * @param coursePartConstraintsService The service for accessing course part
     *        constraints.
     */
    protected AbstractVariableFactory(TeacherConstraintsService teacherConstraintsService,
            CoursePartConstraintsService coursePartConstraintsService) {
        this.teacherConstraintsService = teacherConstraintsService;
        this.coursePartConstraintsService = coursePartConstraintsService;
    }

    /**
     * Creates the variables representing the scheduling of all course parts of a
     * particular week, for all entities having courses on this week.
     *
     * @param model The model in which to create variables.
     * @param week The week on which to schedule courses.
     *
     * @return The created variables.
     */
    public final Map<E, Map<DayOfWeek, V[]>> createVariables(Model model, CalendarWeek week) {
        // Retrieving constraints for the given week.
        var constraints = coursePartConstraintsService.findByWeek(week);

        // Retrieving all entities having courses during the given week.
        var entities = constraints.stream().map(this::getEntity).distinct().toList();

        // Creating the variables for each entity.
        Map<E, Map<DayOfWeek, V[]>> variables = new HashMap<>();
        for (var entity : entities) {
            variables.put(entity, createVariablesForEntity(model, entity, week, constraints));
        }
        return variables;
    }

    /**
     * Gives the entity that is associated with the given constraints.
     *
     * @param constraints The constraints to retrieve the entity of.
     *
     * @return The entity for which the course is being scheduled.
     */
    protected abstract E getEntity(CoursePartConstraints constraints);

    /**
     * Creates the variables representing the scheduling of all course parts for a
     * particular entity on a given week.
     *
     * @param model The model in which to create the variables.
     * @param entity The entity for which to schedule courses.
     * @param week The week on which to schedule courses.
     * @param constraints The constraints applying to the courses being scheduled on
     *        the given week.
     *
     * @return The created variables.
     */
    private Map<DayOfWeek, V[]> createVariablesForEntity(Model model, E entity,
            CalendarWeek week, List<CoursePartConstraints> constraints) {
        int slotsPerDay = week.getSlotsPerDay();

        Map<DayOfWeek, V[]> dayVars = new EnumMap<>(DayOfWeek.class);
        for (DayOfWeek day : DayOfWeek.values()) {
            V[] vars = createVariableArray(slotsPerDay);
            for (int i = 0; i < slotsPerDay; i++) {
                vars[i] = createVariableForSlot(model, entity, week, day, i, constraints);
            }
            dayVars.put(day, vars);
        }

        return dayVars;
    }

    /**
     * Creates the array that will contain the variables representing the courses to
     * schedule on a day.
     *
     * @param slotsPerDay The number of slots on which to schedule courses per day.
     *
     * @return The created array.
     */
    protected abstract V[] createVariableArray(int slotsPerDay);

    /**
     * Creates the variable representing the scheduling of a course part for a particular
     * entity on a given day and slot of this day.
     *
     * @param model The model in which to create the variable.
     * @param entity The entity for which to schedule a course.
     * @param week The week on which to schedule a course.
     * @param day The day on which to schedule a course.
     * @param slot The slot on which to schedule a course.
     * @param constraints The constraints applying to the courses being scheduled on
     *        the given week.
     *
     * @return The created variables.
     */
    protected abstract V createVariableForSlot(Model model, E entity, CalendarWeek week,
            DayOfWeek day, int slot, List<CoursePartConstraints> constraints);

    /**
     * Creates the domain of a variable representing the course scheduled on a slot.
     *
     * @param possibleCourses The possible courses for the slot.
     *
     * @return The domain of the variable.
     */
    protected static int[] createCourseDomain(List<CoursePartConstraints> possibleCourses) {
        // The domain contains 0 in case no course is scheduled.
        int[] courseDomain = new int[possibleCourses.size() + 1];
        for (int i = 0; i < possibleCourses.size(); i++) {
            courseDomain[i + 1] = possibleCourses.get(i).getId().intValue();
        }
        return courseDomain;
    }

}
