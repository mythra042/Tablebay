package fr.univartois.cril.tablebay.model.solver;

public class ScheduleViewDTO {

    private String course;  // nom du cours (ex: "POO")
    private String type;    // PRACTICAL / LECTURE / etc.
    private String teacher; // nom du premier enseignant
    private String room;    // nom de la salle
    private String day;     // LUNDI, MARDI...
    private String time;    // 08:00, 09:30...
    private String group;

    public ScheduleViewDTO() {}

    public ScheduleViewDTO(String course, String type, String teacher, String room, String day, String time, String group) {
        this.course = course != null ? course : "Unknown Course";
        this.type = type != null ? type : "?";
        this.teacher = teacher != null ? teacher : "?";
        this.room = room != null ? room : "?";
        this.day = day != null ? day : "?";
        this.time = time != null ? time : "?";
        this.group = group != null ? group : "?";
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTeacher() {
        return teacher;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }
}
