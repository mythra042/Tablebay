/*
 * TableBay - A Timetabling Application Based on Constraint Programming.
 * Copyright (c) 2024-2025 - CRIL, Univ Artois & CNRS.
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

package fr.univartois.cril.tablebay.controllers.course;

import java.util.List;

import org.mapstruct.factory.Mappers;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fr.univartois.cril.tablebay.dtos.course.StudentGroupDTO;
import fr.univartois.cril.tablebay.entities.course.StudentGroup;
import fr.univartois.cril.tablebay.mappers.course.StudentGroupMapper;
import fr.univartois.cril.tablebay.services.course.StudentGroupService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

/**
 * The StudentGroupController is a REST controller that exposes the management of student
 * groups.
 *
 * @author Hugo Gibaszek
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@RestController
@RequestMapping("/api/group")
public class StudentGroupController {

    /**
     * The service managing student groups.
     */
    private final StudentGroupService studentGroupService;

    /**
     * The mapper for student groups.
     */
    private final StudentGroupMapper mapper = Mappers.getMapper(StudentGroupMapper.class);

    /**
     * Creates a new StudentGroupController.
     *
     * @param studentGroupService The service managing student groups.
     */
    public StudentGroupController(StudentGroupService studentGroupService) {
        this.studentGroupService = studentGroupService;
    }

    /**
     * Gives the list of all student groups.
     *
     * @return The list of all student groups.
     */
    @GetMapping("/all")
    @Operation(description = "Gives the list of all student groups managed by the application.")
    public List<StudentGroupDTO> getAllGroups() {
        List<StudentGroup> groups = studentGroupService.findAll();
        return groups.stream().map(mapper::toDTO).toList();
    }

    /**
     * Creates a new student group.
     *
     * @param group The student group to create.
     *
     * @return The created student group.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(description = "Creates a new group in the application.")
    public StudentGroupDTO createGroup(@Valid @RequestBody StudentGroupDTO group) {
        StudentGroup groupEntity = mapper.fromDTO(group);
        StudentGroup createdGroup = studentGroupService.create(groupEntity);
        return mapper.toDTO(createdGroup);
    }

    /**
     * Adds a subgroup to a parent student group.
     *
     * @param parentId The identifier of the parent student group.
     * @param childId The identifier of the child student group.
     */
    @PutMapping("/{parentId}/subgroups/{childId}")
    @Operation(description = "Adds a student group to its parent group.")
    public void addSubgroup(@PathVariable long parentId, @PathVariable long childId) {
        if (!studentGroupService.addSubgroup(parentId, childId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Deletes a student group from the application.
     *
     * @param id The identifier of the student group to delete.
     */
    @DeleteMapping("/{id}")
    @Operation(description = "Deletes a student group from the application.")
    public void deleteGroup(@PathVariable long id) {
        if (!studentGroupService.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

}
