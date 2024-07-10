package fr.univartois.cril.tablebay.model.teacher;

import fr.univartois.cril.tablebay.model.slots.WeekAvailability;

public class Teacher {
	
	private String name;
	
	private String surname;
	
	private String email;
	
	private String password;
	
	private int minSlots;
	
	private int maxTaughtDays;
	
	private int maxGaps;
	
	private WeekAvailability availability;
	
}
