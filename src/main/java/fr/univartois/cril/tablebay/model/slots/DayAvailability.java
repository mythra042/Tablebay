package fr.univartois.cril.tablebay.model.slots;

public class DayAvailability {

	private Availability[] availability;
	
	private DayAvailability(int nbSlots) {
		availability = new Availability[nbSlots];
    }
	
	public static DayAvailability newRegularDay(int nbSlots) {
        var day = new DayAvailability(nbSlots);
        for (int i = 0; i < nbSlots; i++) {
            day.availability[i] = Availability.AVAILABLE;
        }
        return day;
    }
	
	public static DayAvailability newVacationDay(int nbSlots) {
		var day = new DayAvailability(nbSlots);
		for (int i = 0; i < nbSlots; i++) {
			day.availability[i] = Availability.UNAVAILABLE;
		}
		return day;
	}
	
	public Availability getAvailability(int slot) {
		return availability[slot];
    }
	
	public void setAvailability(int slot, Availability availability) {
		this.availability[slot] = this.availability[slot].or(availability);
	}
	
	public void setAllAvailability(Availability availability) {
		for (int i = 0; i < this.availability.length; i++) {
			setAvailability(i, availability);
		}
	}
	
	public void copyTo(DayAvailability other) {
		for (int i = 0; i < availability.length; i++) {
			other.setAvailability(i, availability[i]);
		}
	}
	
	public int countPossibleSlots() {
        int count = 0;
        for (Availability a : availability) {
            if (a != Availability.UNAVAILABLE) {
                count++;
            }
        }
        return count;
    }
	public int getAvailabilitySize() {
		return availability.length;
	}
	
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < availability.length; i++) {
			sb.append("Slot " + i + ": " + availability[i] + " ");
		}
		return sb.toString();
	}

}
