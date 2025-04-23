package fr.univartois.cril.tablebay.model.slots;

import java.time.DayOfWeek;
import java.util.EnumMap;
import java.util.Map;

public class WeekAvailability {

	private Map<DayOfWeek, DayAvailability> week = new EnumMap<>(DayOfWeek.class);

	private WeekAvailability() {
	}

	public static WeekAvailability newRegularWeek(int nbSlots) {
		WeekAvailability week = new WeekAvailability();
		for (DayOfWeek day : DayOfWeek.values()) {
			week.week.put(day, DayAvailability.newRegularDay(nbSlots));
		}
		return week;
	}

	public static WeekAvailability newVacationWeek(int nbSlots) {
		WeekAvailability week = new WeekAvailability();
		for (DayOfWeek day : DayOfWeek.values()) {
			week.week.put(day, DayAvailability.newVacationDay(nbSlots));
		}
		return week;
	}

	public DayAvailability get(DayOfWeek day) {
		return week.get(day);
	}

	public void copyTo(WeekAvailability other) {
		for (DayOfWeek day : DayOfWeek.values()) {
			this.week.get(day).copyTo(other.week.get(day));
		}
	}

	public int countPossibleSlots() {
		int count = 0;
		for (DayAvailability day : week.values()) {
			count += day.countPossibleSlots();
		}
		return count;
	}
	public void setWeekendsUnavailable() {
        get(DayOfWeek.SATURDAY).setAllAvailability(Availability.UNAVAILABLE);
        get(DayOfWeek.SUNDAY).setAllAvailability(Availability.UNAVAILABLE);
    }
}
