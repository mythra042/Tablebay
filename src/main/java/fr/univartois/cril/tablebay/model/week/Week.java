package fr.univartois.cril.tablebay.model.week;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Week {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate startDate;

    private boolean locked;

    public Week() {
    }

    public Week(LocalDate startDate, boolean locked) {
        this.startDate = startDate;
        this.locked = locked;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }
}
