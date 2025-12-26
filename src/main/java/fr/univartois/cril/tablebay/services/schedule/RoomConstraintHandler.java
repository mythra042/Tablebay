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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.chocosolver.solver.Model;
import org.chocosolver.solver.constraints.extension.Tuples;
import org.chocosolver.solver.variables.IntVar;
import org.springframework.stereotype.Component;

import fr.univartois.cril.tablebay.entities.course.CoursePartConstraints;
import fr.univartois.cril.tablebay.entities.course.Room;

/**
 * The RoomConstraintHandler manages the constraints applying to the rooms assigned to the
 * scheduled courses.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Component
public class RoomConstraintHandler {

    /**
     * Posts the constraints making sure that two courses given on the same slot of the
     * same day are assigned different rooms.
     *
     * @param model The model in which to add the constraints
     * @param variables The variables defined in the model.
     */
    public void allRoomsAreDifferent(Model model, TimetableVariables variables) {
        for (var day : DayOfWeek.values()) {
            for (int slot = 0; slot < variables.week().getSlotsPerDay(); slot++) {
                model.allDifferentExcept0(variables.rooms(day, slot)).post();
            }
        }
    }

    /**
     * Posts constraints making sure that each course part is scheduled in a room that is
     * compatible with this course.
     *
     * @param model The model in which to add the constraints.
     * @param variables The variables defined in the model.
     * @param constraints The constraints for the course parts being scheduled.
     */
    public void coursesAreScheduledInCompatibleRooms(Model model,
            TimetableVariables variables, List<CoursePartConstraints> constraints) {
        var compatibleRooms = computeCompatibleRoomsForCourses(constraints);
        for (var courseVariable : variables.allCourseVariables()) {
            model.table(courseVariable[0], courseVariable[1],
                    computeTuples(courseVariable[0], compatibleRooms));
        }
    }

    /**
     * Computes the rooms that are compatible for each course in the week being scheduled.
     *
     * @param constraints The constraints for the course parts being scheduled.
     *
     * @return The {@link Map} allowing an efficient access to the room compatible with a
     *         course part given by its identifier.
     */
    private Map<Integer, List<Room>> computeCompatibleRoomsForCourses(List<CoursePartConstraints> constraints) {
        Map<Integer, List<Room>> compatibleRooms = new HashMap<>();
        for (var constraint : constraints) {
            compatibleRooms.put(constraint.getId().intValue(), constraint.getCompatibleRooms());
        }
        return compatibleRooms;
    }

    /**
     * Computes the tuples representing the allowed pairs of assignments for a course part
     * and its assigned room.
     *
     * @param courseVar The variable representing the course part.
     * @param compatibleRooms The map of compatible rooms.
     *
     * @return The tuples representing the pair of allowed assignments, based on the
     *         course parts that may be scheduled and their compatible rooms.
     */
    private Tuples computeTuples(IntVar courseVar, Map<Integer, List<Room>> compatibleRooms) {
        // Initially, the tuple (0, 0) is allowed for free slots.
        Tuples tuples = new Tuples();
        tuples.add(0, 0);

        // Finding compatible rooms for all possible courses.
        var iterator = courseVar.getValueIterator(true);
        while (iterator.hasNext()) {
            int course = iterator.next();
            for (var room : compatibleRooms.get(course)) {
                tuples.add(course, room.getId().intValue());
            }
        }
        iterator.dispose();

        return tuples;
    }

}
