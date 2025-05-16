package fr.univartois.cril.tablebay.repository;

import fr.univartois.cril.tablebay.model.group.StudentGroup;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentGroupRepository extends JpaRepository<StudentGroup, Long> {
}
