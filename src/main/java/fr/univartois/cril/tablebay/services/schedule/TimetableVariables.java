/**
 * Ce logiciel est distribué à des fins éducatives.
 *
 * Il est fourni "tel quel", sans garantie d’aucune sorte, explicite
 * ou implicite, notamment sans garantie de qualité marchande, d’adéquation
 * à un usage particulier et d’absence de contrefaçon.
 * En aucun cas, les auteurs ou titulaires du droit d’auteur ne seront
 * responsables de tout dommage, réclamation ou autre responsabilité, que ce
 * soit dans le cadre d’un contrat, d’un délit ou autre, en provenance de,
 * consécutif à ou en relation avec le logiciel ou son utilisation, ou avec
 * d’autres éléments du logiciel.
 *
 * (c) 2025 Romain Wallon - Université d'Artois.
 * Tous droits réservés.
 */

package fr.univartois.cril.tablebay.services.schedule;

import java.time.DayOfWeek;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Stream;

import org.chocosolver.solver.variables.IntVar;

import fr.univartois.cril.tablebay.entities.course.CoursePartConstraints;
import fr.univartois.cril.tablebay.entities.course.StudentGroup;
import fr.univartois.cril.tablebay.entities.teacher.Teacher;
import fr.univartois.cril.tablebay.entities.week.CalendarWeek;

/**
 * The TimetableVariables stores the variables associated with the scheduling of courses
 * in a particular week.
 *
 * @param week The week in which courses are scheduled.
 * @param courseVariables The variables representing the scheduled courses and their
 *        assigned rooms for each group.
 * @param teacherVariables The variables representing the scheduled courses for each
 *        teacher.
 * @param courseIndexVariables The variables representing the indices of the slots on
 *        which courses are scheduled.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public record TimetableVariables(
        CalendarWeek week,
        Map<StudentGroup, Map<DayOfWeek, IntVar[][]>> courseVariables,
        Map<Teacher, Map<DayOfWeek, IntVar[]>> teacherVariables,
        Map<StudentGroup, Map<Integer, IntVar>> courseIndexVariables) {

    /**
     * Gives an {@link Iterable} view of all the course variables defined in the model.
     * A course variable is a pair of variables, the first one being the scheduled course
     * and the second one its assigned room.
     *
     * @return All course variables defined in the model.
     */
    public Iterable<IntVar[]> allCourseVariables() {
        return () -> courseVariables.values().stream()
                .map(Map::values)
                .flatMap(Collection::stream)
                .flatMap(Stream::of)
                .iterator();
    }

    /**
     * Gives the array of all the course variables defined in the model for a given group.
     *
     * @param group The group to get the course variables of.
     *
     * @return All course variables defined in the model for the group.
     */
    public IntVar[] allCourseVariables(StudentGroup group) {
        return courseVariables.get(group).values().stream()
                .flatMap(Stream::of)
                .map(v -> v[0])
                .toArray(IntVar[]::new);
    }

    /**
     * Gives the array of variables representing the courses scheduled on the given day at
     * the given slot.
     *
     * @param day The day of the scheduled courses.
     * @param slot The slot of the scheduled courses.
     *
     * @return The array of the courses
     */
    public IntVar[] courses(DayOfWeek day, int slot) {
        int index = 0;
        IntVar[] courses = new IntVar[courseVariables.size()];

        for (var course : courseVariables.values()) {
            courses[index] = course.get(day)[slot][0];
            index++;
        }

        return courses;
    }

    /**
     * Gives the array of variables representing the rooms assigned to the courses
     * scheduled on the given day at the given slot.
     *
     * @param day The day of the scheduled courses.
     * @param slot The slot of the scheduled courses.
     *
     * @return The array of the assigned rooms.
     */
    public IntVar[] rooms(DayOfWeek day, int slot) {
        int index = 0;
        IntVar[] rooms = new IntVar[courseVariables.size()];

        for (var course : courseVariables.values()) {
            rooms[index] = course.get(day)[slot][1];
            index++;
        }

        return rooms;
    }

    /**
     * Gives the variable representing the course taught by a teacher on a given day at a
     * given slot.
     *
     * @param teacher The teacher to get the course of.
     * @param day The day of the scheduled course.
     * @param slot The slot of the scheduled course.
     *
     * @return The variable representing the course.
     */
    public IntVar teacherCourse(Teacher teacher, DayOfWeek day, int slot) {
        return teacherVariables.get(teacher).get(day)[slot];
    }

    /**
     * Gives the variable representing the index of the slot on which a course has been
     * scheduled for a given course.
     *
     * @param group The group of the variable to get.
     * @param coursePart The course part to get the index of.
     *
     * @return The variable representing the course index.
     */
    public IntVar courseIndex(StudentGroup group, CoursePartConstraints coursePart) {
        return courseIndexVariables.get(group).get(coursePart.getId().intValue());
    }

}
