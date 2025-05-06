package fr.univartois.cril.tablebay.repository;

import fr.univartois.cril.tablebay.model.week.Week;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface WeekRepository extends JpaRepository<Week, Long> {
    
    Optional<Week> findByStartDate(LocalDate startDate);

}
