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

package fr.univartois.cril.tablebay.services.course;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import fr.univartois.cril.tablebay.entities.course.StudentGroup;
import fr.univartois.cril.tablebay.repositories.course.StudentGroupRepository;
import jakarta.transaction.Transactional;

/**
 * The StudentGroupService is the service for dealing with {@link StudentGroup} entities.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Service
public class StudentGroupService {

    /**
     * The student group repository used to retrieve student group information from the
     * database.
     */
    private final StudentGroupRepository studentGroupRepository;

    /**
     * Creates a new StudentGroupService.
     *
     * @param studentGroupRepository The student group repository used to retrieve student
     *        group information from the database.
     */
    public StudentGroupService(StudentGroupRepository studentGroupRepository) {
        this.studentGroupRepository = studentGroupRepository;
    }

    /**
     * Creates a new student group in the database.
     *
     * @param studentGroup The student group to create.
     *
     * @return The created student group.
     */
    public StudentGroup create(StudentGroup studentGroup) {
        return studentGroupRepository.save(studentGroup);
    }

    /**
     * Adds a subgroup to a parent student group.
     *
     * @param parentId The identifier of the parent student group.
     * @param childId The identifier of the child student group.
     *
     * @return Whether the group was successfully added (i.e., both groups exist).
     */
    @Transactional
    public boolean addSubgroup(long parentId, long childId) {
        // Retrieving both groups.
        var parent = studentGroupRepository.findById(parentId);
        var child = studentGroupRepository.findById(childId);

        // If one of the groups does not exist, adding fails.
        if (parent.isEmpty() || child.isEmpty()) {
            return false;
        }

        // Adding the child to the parent.
        var actualParent = parent.get();
        var actualChild = child.get();
        actualParent.addSubgroup(actualChild);
        studentGroupRepository.save(actualParent);
        studentGroupRepository.save(actualChild);
        return true;
    }

    /**
     * Retrieves all student groups from the database.
     *
     * @return The list of all student groups.
     */
    public List<StudentGroup> findAll() {
        return studentGroupRepository.findAll();
    }

    /**
     * Retrieves a student group by its identifier.
     *
     * @param id The identifier of the student group to retrieve.
     *
     * @return The student group with the given identifier, if it exists.
     */
    public Optional<StudentGroup> findById(long id) {
        return studentGroupRepository.findById(id);
    }

    /**
     * Deletes a student group from the database.
     *
     * @param id The id of the student group to delete.
     *
     * @return Whether the deletion was successful.
     */
    @Transactional
    public boolean delete(long id) {
        if (studentGroupRepository.existsById(id)) {
            studentGroupRepository.deleteById(id);
            return true;
        }
        return false;
    }

}
