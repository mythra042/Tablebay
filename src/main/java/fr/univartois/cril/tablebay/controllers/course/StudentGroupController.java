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

package fr.univartois.cril.tablebay.controllers.course;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fr.univartois.cril.tablebay.dtos.course.CreateStudentGroupDTO;
import fr.univartois.cril.tablebay.dtos.course.StudentGroupDTO;
import fr.univartois.cril.tablebay.mappers.course.StudentGroupMapper;
import fr.univartois.cril.tablebay.services.course.StudentGroupService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Student Groups", description = "Manages the student groups attending the courses that can be scheduled.")
public class StudentGroupController {

    /**
     * The service managing student groups.
     */
    private final StudentGroupService studentGroupService;

    /**
     * The mapper for student groups.
     */
    private final StudentGroupMapper mapper;

    /**
     * Creates a new StudentGroupController.
     *
     * @param studentGroupService The service managing student groups.
     * @param mapper The mapper for student groups.
     */
    public StudentGroupController(StudentGroupService studentGroupService,
            StudentGroupMapper mapper) {
        this.studentGroupService = studentGroupService;
        this.mapper = mapper;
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
    @ApiResponse(responseCode = "201", description = "The group has been succesfully created.")
    @ApiResponse(responseCode = "400", description = "The group is ill formed.")
    public StudentGroupDTO createGroup(@Valid @RequestBody CreateStudentGroupDTO group) {
        var groupEntity = mapper.fromCreateDTO(group);
        var createdGroup = studentGroupService.create(groupEntity);
        return mapper.toDTO(createdGroup);
    }

    /**
     * Gives the list of all student groups.
     *
     * @return The list of all student groups.
     */
    @GetMapping("/all")
    @Operation(description = "Gives the list of all student groups managed by the application.")
    @ApiResponse(responseCode = "200", description = "This request always succeeds.")
    public List<StudentGroupDTO> getAllGroups() {
        var groups = studentGroupService.findAll();
        return groups.stream().map(mapper::toDTO).toList();
    }

    /**
     * Gives the student group with the given identifier.
     *
     * @param id The identifier of the student group to get.
     *
     * @return The student group with the given identifier
     */
    @GetMapping("/{id}")
    @Operation(description = "Gives the student group having the given identifier.")
    @ApiResponse(responseCode = "200", description = "The student group has been retrieved.")
    @ApiResponse(responseCode = "404", description = "The student group does not exist.")
    public StudentGroupDTO getGroupById(
            @PathVariable
            @Parameter(description = "The identifier of the student group.", example = "2", required = true)
            long id) {
        var group = studentGroupService.findById(id);
        if (group.isPresent()) {
            return mapper.toDTO(group.get());
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    /**
     * Deletes a student group from the application.
     *
     * @param id The identifier of the student group to delete.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(description = "Deletes a student group from the application.")
    @ApiResponse(responseCode = "204", description = "The student group has been deleted.")
    @ApiResponse(responseCode = "404", description = "The student group does not exist.")
    public void deleteGroup(
            @PathVariable
            @Parameter(description = "The identifier of the student group to delete.", example = "2", required = true)
            long id) {
        if (!studentGroupService.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

}
