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
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public record TimetableVariables(
        CalendarWeek week,
        Map<StudentGroup, Map<DayOfWeek, IntVar[][]>> courseVariables,
        Map<Teacher, Map<DayOfWeek, IntVar[]>> teacherVariables) {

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
        }

        return rooms;
    }

}
