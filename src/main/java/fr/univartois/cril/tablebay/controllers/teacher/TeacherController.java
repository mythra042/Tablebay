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

package fr.univartois.cril.tablebay.controllers.teacher;

import java.util.List;

import org.mapstruct.factory.Mappers;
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

import fr.univartois.cril.tablebay.dtos.teacher.TeacherDTO;
import fr.univartois.cril.tablebay.entities.teacher.Teacher;
import fr.univartois.cril.tablebay.mappers.teacher.TeacherMapper;
import fr.univartois.cril.tablebay.services.teacher.TeacherService;
import io.swagger.v3.oas.annotations.Operation;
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
public class TeacherController {

    /**
     * The service managing the teachers.
     */
    private final TeacherService teacherService;

    /**
     * The mapper for teachers.
     */
    private final TeacherMapper mapper = Mappers.getMapper(TeacherMapper.class);

    /**
     * Creates a new TeacherController.
     *
     * @param teacherService The service managing the teachers.
     */
    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    /**
     * Gives the list of all teachers.
     *
     * @return The list of all teachers.
     */
    @GetMapping("/all")
    @Operation(description = "Gives the list of all teachers managed by the application.")
    public List<TeacherDTO> getAllTeachers() {
        List<Teacher> teachers = teacherService.findAll();
        return teachers.stream().map(mapper::toDTO).toList();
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
    public TeacherDTO createTeacher(@Valid @RequestBody TeacherDTO teacher) {
        Teacher teacherEntity = mapper.fromDTO(teacher);
        Teacher savedTeacher = teacherService.create(teacherEntity);
        return mapper.toDTO(savedTeacher);
    }

    /**
     * Deletes a teacher from the application.
     *
     * @param id The identifier of the teacher to delete.
     */
    @DeleteMapping("/{id}")
    @Operation(description = "Deletes a teacher from the application.")
    public void deleteTeacher(@PathVariable long id) {
        if (!teacherService.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

}
