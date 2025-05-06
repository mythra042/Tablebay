package fr.univartois.cril.tablebay.model.group;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class StudentGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    
    @Enumerated(EnumType.STRING)
    private GroupType type;
    
    @ManyToOne
    @JoinColumn(name = "parent_group_id")
    private StudentGroup parentGroup;
    
    @OneToMany(mappedBy = "parentGroup", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<StudentGroup> childGroups = new ArrayList<>();
    
    // Default constructor
    public StudentGroup() {}
    
    public StudentGroup(String name, GroupType type) {
        this.name = name;
        this.type = type;
    }
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public GroupType getType() {
        return type;
    }
    
    public void setType(GroupType type) {
        this.type = type;
    }
    
    
    public StudentGroup getParentGroup() {
        return parentGroup;
    }
    
    public void setParentGroup(StudentGroup parentGroup) {
        this.parentGroup = parentGroup;
    }
    
    public List<StudentGroup> getChildGroups() {
        return childGroups;
    }
    
    public void setChildGroups(List<StudentGroup> childGroups) {
        this.childGroups = childGroups;
    }
    
    /**
     * Adds a child group to this group
     * @param childGroup The group to add as a child
     */
    public void addChildGroup(StudentGroup childGroup) {
        childGroups.add(childGroup);
        childGroup.setParentGroup(this);
    }
    
    /**
     * Gets all groups affected by this group,
     * including all descendant groups
     * 
     * @return A list containing all descendant groups
     */
    public List<StudentGroup> getAllAffectedGroups() {
        List<StudentGroup> result = new ArrayList<>();
        
        for (StudentGroup child : childGroups) {
            result.add(child);
            result.addAll(child.getAllAffectedGroups());
        }
        
        return result;
    }
    
    @Override
    public String toString() {
        return name;
    }
}