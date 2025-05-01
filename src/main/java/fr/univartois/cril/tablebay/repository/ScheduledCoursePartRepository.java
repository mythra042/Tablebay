package fr.univartois.cril.tablebay.repository;

import fr.univartois.cril.tablebay.model.solver.ScheduledCoursePart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ScheduledCoursePartRepository extends JpaRepository<ScheduledCoursePart, Long> {
}
