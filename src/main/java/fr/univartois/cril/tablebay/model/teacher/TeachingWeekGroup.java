package fr.univartois.cril.tablebay.model.teacher;

import fr.univartois.cril.tablebay.model.slots.WeekAvailability;
import java.time.DayOfWeek;
import java.util.Map;

public class TeachingWeekGroup {

    Map<DayOfWeek, TeachingSlot[]> slots;

}