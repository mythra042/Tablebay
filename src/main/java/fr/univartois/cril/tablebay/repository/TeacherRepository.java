package fr.univartois.cril.tablebay.repository;

import fr.univartois.cril.tablebay.model.teacher.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
}
