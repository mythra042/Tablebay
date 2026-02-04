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

package fr.univartois.cril.tablebay.controllers.teacher;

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

import fr.univartois.cril.tablebay.dtos.teacher.CreateTeacherDTO;
import fr.univartois.cril.tablebay.dtos.teacher.TeacherDTO;
import fr.univartois.cril.tablebay.mappers.teacher.TeacherMapper;
import fr.univartois.cril.tablebay.services.teacher.TeacherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * The TeacherController is a REST controller that exposes the management of the teachers
 * that are responsible for teaching the courses scheduled in the application.
 *
 * @author Hugo Gibaszek
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@RestController
@RequestMapping("/api/teacher")
@Tag(name = "Teachers", description = "Manages the teachers of the courses that can be scheduled.")
public class TeacherController {

    /**
     * The service managing the teachers.
     */
    private final TeacherService teacherService;

    /**
     * The mapper for teachers.
     */
    private final TeacherMapper mapper;

    /**
     * Creates a new TeacherController.
     *
     * @param teacherService The service managing the teachers.
     * @param mapper The mapper for teachers.
     */
    public TeacherController(TeacherService teacherService, TeacherMapper mapper) {
        this.teacherService = teacherService;
        this.mapper = mapper;
    }

    /**
     * Creates a new teacher.
     *
     * @param teacher The teacher to create.
     *
     * @return The created teacher.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(description = "Creates a new teacher in the application.")
    @ApiResponse(responseCode = "201", description = "Teacher has been successfully created.")
    @ApiResponse(responseCode = "400", description = "Teacher data is invalid.")
    @ApiResponse(responseCode = "409", description = "Teacher already exists.")
    public TeacherDTO createTeacher(@Valid @RequestBody CreateTeacherDTO teacher) {
        var teacherEntity = mapper.fromCreateDTO(teacher);
        var savedTeacher = teacherService.create(teacherEntity);
        if (savedTeacher.isPresent()) {
            return mapper.toDTO(savedTeacher.get());
        }
        throw new ResponseStatusException(HttpStatus.CONFLICT);
    }

    /**
     * Gives the list of all teachers.
     *
     * @return The list of all teachers.
     */
    @GetMapping("/all")
    @Operation(description = "Gives the list of all teachers managed by the application.")
    @ApiResponse(responseCode = "200", description = "This request always succeeds.")
    public List<TeacherDTO> getAllTeachers() {
        var teachers = teacherService.findAll();
        return teachers.stream().map(mapper::toDTO).toList();
    }

    /**
     * Deletes a teacher from the application.
     *
     * @param id The identifier of the teacher to delete.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(description = "Deletes a teacher from the application.")
    @ApiResponse(responseCode = "204", description = "The teacher has been succesfully deleted.")
    @ApiResponse(responseCode = "400", description = "The identifier is not a valid integer.")
    @ApiResponse(responseCode = "404", description = "No teacher with the given identifier exists.")
    public void deleteTeacher(
            @PathVariable
            @Parameter(description = "The identifier of the teacher to delete.", example = "2", required = true)
            long id) {
        if (!teacherService.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

}
