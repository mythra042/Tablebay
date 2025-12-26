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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fr.univartois.cril.tablebay.dtos.course.CoursePartDTO;
import fr.univartois.cril.tablebay.entities.course.CoursePart;
import fr.univartois.cril.tablebay.mappers.course.CoursePartMapper;
import fr.univartois.cril.tablebay.services.course.CoursePartService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

/**
 * The CoursePartController is a REST controller that exposes the management of course
 * parts.
 *
 * @author Hugo Gibaszek
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@RestController
@RequestMapping("/api/course-part")
public class CoursePartController {

    /**
     * The service managing course parts.
     */
    private final CoursePartService coursePartService;

    /**
     * The mapper for course parts.
     */
    private final CoursePartMapper mapper = Mappers.getMapper(CoursePartMapper.class);

    /**
     * Creates a new CoursePartController.
     *
     * @param coursePartService The service managing course parts.
     */
    public CoursePartController(CoursePartService coursePartService) {
        this.coursePartService = coursePartService;
    }

    /**
     * Gives the list of all course parts.
     *
     * @return The list of all course parts.
     */
    @GetMapping("/all")
    @Operation(description = "Gives the list of all course parts managed by the application.")
    public List<CoursePartDTO> getAllCourseParts() {
        List<CoursePart> courseParts = coursePartService.findAll();
        return courseParts.stream().map(mapper::toDTO).toList();
    }

    /**
     * Creates a new course part.
     *
     * @param course The course part to create.
     *
     * @return The created course part.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(description = "Creates a new course part in the application.")
    public CoursePartDTO createCourse(@Valid @RequestBody CoursePartDTO course) {
        CoursePart coursePartEntity = mapper.fromDTO(course);
        CoursePart createdCoursePart = coursePartService.create(coursePartEntity);
        return mapper.toDTO(createdCoursePart);
    }

    /**
     * Deletes a course part from the application.
     *
     * @param id The identifier of the course part to delete.
     */
    @DeleteMapping("/{id}")
    @Operation(description = "Deletes a course part from the application.")
    public void deleteCourse(@PathVariable long id) {
        if (!coursePartService.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

}
