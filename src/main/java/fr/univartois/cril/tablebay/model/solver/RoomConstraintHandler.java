package fr.univartois.cril.tablebay.model.solver;

import org.chocosolver.solver.Model;
import java.util.List;

public class RoomConstraintHandler {
    private final Model model;

    public RoomConstraintHandler(Model model) {
        this.model = model;
    }
    /**
     * Adds constraints to prevent room conflicts
     * Ensures that no two sessions use the same room at overlapping times
     */
    public void roomsNoOverlap(List<ScheduledCoursePart> allScheduledParts) {
        for (int i = 0; i < allScheduledParts.size(); i++) {
            for (int j = i + 1; j < allScheduledParts.size(); j++) {
                ScheduledCoursePart s1 = allScheduledParts.get(i);
                ScheduledCoursePart s2 = allScheduledParts.get(j);
                int dur1 = s1.getCoursePart().getSlotDuration();
                int dur2 = s2.getCoursePart().getSlotDuration();
                
                model.ifThen(
                    model.arithm(s1.getRoomIndex(), "=", s2.getRoomIndex()),
                    model.or(
                        model.arithm(s1.getStartTime(), ">=", s2.getStartTime(), "+", dur2),
                        model.arithm(s2.getStartTime(), ">=", s1.getStartTime(), "+", dur1)
                    )
                );
            }
        }
    }
}