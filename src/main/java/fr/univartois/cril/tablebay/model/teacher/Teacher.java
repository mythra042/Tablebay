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

	public Teacher teacher(String name, String surname, String email,String password,int minSlots,int maxTaughtDays,int maxGaps, WeekAvailability availability){
		this.name = name;
		this.surname = surname;
		this.email = email;
		this.password = password;
		this.minSlots = minSlots;
		this.maxTaughtDays = maxTaughtDays;
		this.maxGaps = maxGaps;
		this.availability = availability;
        return this;
	}
    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public int getMinSlots() {
        return minSlots;
    }

    public int getMaxTaughtDays() {
        return maxTaughtDays;
    }

    public int getMaxGaps() {
        return maxGaps;
    }

    public WeekAvailability getAvailability() {
        return availability;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setMinSlots(int minSlots) {
        this.minSlots = minSlots;
    }

    public void setMaxTaughtDays(int maxTaughtDays) {
        this.maxTaughtDays = maxTaughtDays;
    }

    public void setMaxGaps(int maxGaps) {
        this.maxGaps = maxGaps;
    }

    public void setAvailability(WeekAvailability availability) {
        this.availability = availability;
    }
}
