package fr.univartois.cril.tablebay.dto;

public class TeacherViewDTO {
    private Long id;
    private String name;
    private String surname;
    private String email;

    public TeacherViewDTO() {}

    public TeacherViewDTO(Long id, String name, String surname, String email) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.email = email;
    }

    public Long getId() {
        return id;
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
}
