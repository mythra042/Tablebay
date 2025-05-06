package fr.univartois.cril.tablebay.service;

import fr.univartois.cril.tablebay.model.week.Week;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class WeekValidator {

    /**
     * Vérifie si la semaine est verrouillée. Si c'est le cas, une exception est levée pour bloquer l'action.
     *
     * @param week La semaine à vérifier
     */
    public void checkNotLocked(Week week) {
        if (week.isLocked()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La semaine est verrouillée, modification interdite.");
        }
    }
}
