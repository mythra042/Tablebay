package fr.univartois.cril.tablebay.model.room;

import fr.univartois.cril.tablebay.model.course.CourseType;

public class Room {
	
	private String name;
	
    public Room(String name) {
        this.name = name;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    @Override
    public String toString() {
        return name;
    }
}
