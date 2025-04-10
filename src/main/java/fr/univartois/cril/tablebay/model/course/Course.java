package fr.univartois.cril.tablebay.model.course;

import fr.univartois.cril.tablebay.model.teacher.Teacher;
import java.util.ArrayList;
import java.util.List;
public class Course {
	private String name;

	private int totalHours;
	
	private Teacher responsible;
	
	private CoursePart lecture;
	
	private CoursePart tutorial;
	
	private CoursePart practical;

    public Course(String name, int totalHours, Teacher responsible) {
        this.name = name;
        this.totalHours = totalHours;
        this.responsible = responsible;
    }

	public String getName() {
        return this.name;
    }
    
    public int getTotalHours() {
        return totalHours;
    }
    
    public Teacher getResponsible() {
        return this.responsible;
    }
    
    public void setResponsible(Teacher responsible) {
        this.responsible = responsible;
    }
    
    public CoursePart getLecture() {
        return this.lecture;
    }
    
    public void setLecture(CoursePart lecture) {
        this.lecture = lecture;
    }
    
    public CoursePart getTutorial() {
        return this.tutorial;
    }
    
    public void setTutorial(CoursePart tutorial) {
        this.tutorial = tutorial;
    }
    
    public CoursePart getPractical() {
        return this.practical;
    }
    
    public void setPractical(CoursePart practical) {
        this.practical = practical;
    }
    
    public List<CoursePart> getAllCourseParts() {
        List<CoursePart> parts = new ArrayList<>();
        if (lecture != null) parts.add(lecture);
        if (tutorial != null) parts.add(tutorial);
        if (practical != null) parts.add(practical);
        return parts;
    }
    
    @Override
    public String toString() {
        return this.name;
    }
}
