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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.variables.IntVar;
import org.springframework.stereotype.Component;

import fr.univartois.cril.tablebay.entities.course.CoursePartConstraints;
import fr.univartois.cril.tablebay.entities.course.Room;
import fr.univartois.cril.tablebay.entities.course.StudentGroup;
import fr.univartois.cril.tablebay.entities.week.CalendarWeek;
import fr.univartois.cril.tablebay.services.course.CoursePartConstraintsService;
import fr.univartois.cril.tablebay.services.teacher.TeacherConstraintsService;

/**
 * The CourseVariableFactory is the component responsible for creating the variables used
 * in the constraint programming model for scheduling courses in a particular week and
 * assigning them rooms.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Component
public class CourseVariableFactory extends AbstractVariableFactory<StudentGroup, IntVar[]> {

    /**
     * Creates a new CourseVariableFactory.
     *
     * @param teacherConstraintsService The service for accessing teacher constraints.
     * @param coursePartConstraintsService The service for accessing course part
     *        constraints.
     */
    public CourseVariableFactory(TeacherConstraintsService teacherConstraintsService,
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
    protected StudentGroup getEntity(CoursePartConstraints constraints) {
        return constraints.getGroup();
    }

    /*
     * (non-Javadoc)
     *
     * @see fr.univartois.cril.tablebay.services.schedule.AbstractVariableFactory#
     * createVariableArray(int)
     */
    @Override
    protected IntVar[][] createVariableArray(int slotsPerDay) {
        return new IntVar[slotsPerDay][];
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
    protected IntVar[] createVariableForSlot(Model model, StudentGroup group,
            CalendarWeek week, DayOfWeek day, int slot, List<CoursePartConstraints> constraints) {
        if (!week.isAvailableFor(day, slot)) {
            // If the slot is globally unavailable, no course can be scheduled.
            return new IntVar[] { model.intVar(0), model.intVar(0) };
        }

        // Filtering courses that are available on the given slot.
        var possibleCourses = constraints.stream()
                .filter(c -> c.getGroup().equals(group))
                .filter(c -> teacherConstraintsService.isTeacherAvailable(c.getTeacher(), week, day, slot))
                .filter(c -> c.isAvailableFor(day, slot))
                .toList();

        // Creating the variables for the course and its room.
        int[] courseDomain = createCourseDomain(possibleCourses);
        int[] roomDomain = createRoomDomain(possibleCourses);
        return new IntVar[] { model.intVar(courseDomain), model.intVar(roomDomain) };
    }

    /**
     * Creates the domain of a variable representing the room assigned to a course
     * scheduled on a slot.
     *
     * @param possibleCourses The possible courses for the slot.
     *
     * @return The domain of the variable.
     */
    private static int[] createRoomDomain(List<CoursePartConstraints> possibleCourses) {
        // Collecting and flattening all compatible rooms.
        Set<Room> possibleRooms = new HashSet<>();
        for (var course : possibleCourses) {
            possibleRooms.addAll(course.getCompatibleRooms());
        }

        // The domain contains 0 in case no course is scheduled.
        int roomIndex = 1;
        int[] roomDomain = new int[possibleRooms.size() + 1];
        for (var room : possibleRooms) {
            roomDomain[roomIndex] = room.getId().intValue();
            roomIndex++;
        }
        return roomDomain;
    }

}
