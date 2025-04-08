package fr.univartois.cril.tablebay.model.tablebay;
import org.chocosolver.solver.Model;
import org.chocosolver.solver.Solver;
import org.chocosolver.solver.variables.IntVar;


import fr.univartois.cril.tablebay.model.course.CoursePart;
import fr.univartois.cril.tablebay.model.teacher.Teacher;
import fr.univartois.cril.tablebay.model.solver.TimeTableSolver;
import fr.univartois.cril.tablebay.model.slots.WeekAvailability;
import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.model.course.CourseType;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Teacher t1 = new Teacher();
        t1.setName("Alice");

        CoursePart c1 = new CoursePart(); 
        c1.setTeachers(List.of(t1));

        CoursePart c2 = new CoursePart();
        c2.setTeachers(List.of(t1));

        List<CoursePart> courses = List.of(c1, c2);
        List<Teacher> teachers = List.of(t1);

        TimeTableSolver solver = new TimeTableSolver(courses, teachers, 10); 
        solver.solve();
    }
}
