package fr.univartois.cril.tablebay.repository;

import fr.univartois.cril.tablebay.model.course.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
}
