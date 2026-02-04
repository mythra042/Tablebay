/*
 * TableBay - A Timetabling Application Based on Constraint Programming.
 * Copyright (c) 2024-2026 - CRIL, Univ Artois & CNRS.
 * All rights reserved.
 *
 * This library is free software; you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as
 * published by the Free Software Foundation; either version 3 of the
 * License, or (at your option) any later version.
 *
 * This library is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this library.
 * If not, see http://www.gnu.org/licenses.
 */

package fr.univartois.cril.tablebay.entities.course;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

/**
 * The StudentGroup represents a group of students that can attend courses.
 * Groups are organized in a hierarchical structure, so that a group can have a parent
 * group and several sub-groups for greater lectures or smaller tutorials/practicals.
 *
 * @author Jonathan Patyk
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Entity
public class StudentGroup {

    /**
     * The unique identifier of this group.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The name of this group.
     */
    private String name;

    /**
     * The size of this group (in number of students).
     */
    private int size;

    /**
     * The type of courses this group attends.
     */
    @Enumerated(EnumType.STRING)
    private CourseType courseType;

    /**
     * The parent of this group (if any).
     */
    @ManyToOne
    private StudentGroup parentGroup;

    /**
     * The sub-groups of this group.
     */
    @OneToMany(mappedBy = "parentGroup", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<StudentGroup> subgroups = new ArrayList<>();

    /**
     * Sets the unique identifier of this group.
     *
     * @param id The unique identifier to set.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gives the unique identifier of this group.
     *
     * @return The unique identifier of this group.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the name of this group.
     *
     * @param name The name to set.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gives the name of this group.
     *
     * @return The name of this group.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the size of this group.
     *
     * @param size The size to set.
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * Gives the size of this group.
     *
     * @return The size of this group.
     */
    public int getSize() {
        return size;
    }

    /**
     * Sets the type of courses this group attends.
     *
     * @param type The course type to set.
     */
    public void setCourseType(CourseType type) {
        this.courseType = type;
    }

    /**
     * Gives the type of courses this group attends.
     *
     * @return The course type of this group.
     */
    public CourseType getCourseType() {
        return courseType;
    }

    /**
     * Sets the parent group of this group.
     *
     * @param parentGroup The parent group to set.
     */
    public void setParentGroup(StudentGroup parentGroup) {
        this.parentGroup = parentGroup;
    }

    /**
     * Gives the parent group of this group.
     *
     * @return The parent group of this group.
     */
    public StudentGroup getParentGroup() {
        return parentGroup;
    }

    /**
     * Sets the sub-groups of this group.
     *
     * @param subgroups The sub-groups to set.
     */
    public void setSubgroups(List<StudentGroup> subgroups) {
        this.subgroups = subgroups;
    }

    /**
     * Gives the sub-groups of this group.
     *
     * @return The sub-groups of this group.
     */
    public List<StudentGroup> getSubgroups() {
        return subgroups;
    }

    /**
     * Adds a sub-group to this group.
     *
     * @param subgroup The subgroup to add.
     */
    public void addSubgroup(StudentGroup subgroup) {
        subgroups.add(subgroup);
        subgroup.setParentGroup(this);
    }

    /**
     * Gives all sub-groups of this group, including nested sub-groups.
     *
     * @return The list of all sub-groups under this group.
     */
    public List<StudentGroup> getAllSubgroups() {
        List<StudentGroup> allGroups = new ArrayList<>();
        for (var subgroup : subgroups) {
            allGroups.add(subgroup);
            allGroups.addAll(subgroup.getAllSubgroups());
        }
        return allGroups;
    }

    /*
     * (non-Javadoc)
     *
     * @see java.lang.Object#hashCode()
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /*
     * (non-Javadoc)
     *
     * @see java.lang.Object#equals(java.lang.Object)
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj instanceof StudentGroup other) {
            return Objects.equals(id, other.id);
        }

        return false;
    }

    /*
     * (non-Javadoc)
     *
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return String.format("%s (%d students)", name, size);
    }

}
