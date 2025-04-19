package fr.univartois.cril.tablebay.repository;

import fr.univartois.cril.tablebay.model.course.CoursePart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoursePartRepository extends JpaRepository<CoursePart, Long> {
}
