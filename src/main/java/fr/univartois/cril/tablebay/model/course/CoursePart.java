package fr.univartois.cril.tablebay.model.course;

import java.util.List;

import fr.univartois.cril.tablebay.model.room.Room;
import fr.univartois.cril.tablebay.model.teacher.Teacher;

public class CoursePart {
	
	private CourseType type;
	
	private int slotDuration;
	
	private int nbSlots;
	
	private List<Room> compatibleRooms;
	
	private List<Teacher> teachers;

	public List<Teacher> getTeachers() {
		return teachers;
	}
	
	public void setTeachers(List<Teacher> teachers) {
		this.teachers = teachers;
	}
	
	public int getSlotDuration() {
		return slotDuration;
	}

}
