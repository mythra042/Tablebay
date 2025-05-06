package fr.univartois.cril.tablebay.dto;

import fr.univartois.cril.tablebay.model.course.CoursePartOrder;

public class WeeklyDistributionDTO {
    private int lecture;
    private int tutorial;
    private int practical;
    private CoursePartOrder lectureOrder;
    private CoursePartOrder tutorialOrder;
    private CoursePartOrder practicalOrder;

    public int getLecture() {
        return lecture;
    }

    public void setLecture(int lecture) {
        this.lecture = lecture;
    }

    public int getTutorial() {
        return tutorial;
    }

    public void setTutorial(int tutorial) {
        this.tutorial = tutorial;
    }

    public int getPractical() {
        return practical;
    }

    public void setPractical(int practical) {
        this.practical = practical;
    }

    public CoursePartOrder getLectureOrder() {
        return lectureOrder;
    }
    
    public void setLectureOrder(CoursePartOrder lectureOrder) {
        this.lectureOrder = lectureOrder;
    }
    
    public CoursePartOrder getPracticalOrder() {
        return practicalOrder;
    }
    
    public void setPracticalOrder(CoursePartOrder practicalOrder) {
        this.practicalOrder = practicalOrder;
    }

    public CoursePartOrder getTutorialOrder() {
        return tutorialOrder;
    }
    
    public void setTutorialOrder(CoursePartOrder tutorialOrder) {
        this.tutorialOrder = tutorialOrder;
    }
    
}
