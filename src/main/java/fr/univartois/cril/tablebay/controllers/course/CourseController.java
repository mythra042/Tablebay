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

import fr.univartois.cril.tablebay.dtos.course.CourseDTO;
import fr.univartois.cril.tablebay.entities.course.Course;
import fr.univartois.cril.tablebay.mappers.course.CourseMapper;
import fr.univartois.cril.tablebay.services.course.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

/**
 * The CourseController is a REST controller that exposes the management of courses.
 *
 * @author Hugo Gibaszek
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@RestController
@RequestMapping("/api/course")
public class CourseController {

    /**
     * The service managing courses.
     */
    private final CourseService courseService;

    /**
     * The mapper for courses.
     */
    private final CourseMapper mapper = Mappers.getMapper(CourseMapper.class);

    /**
     * Creates a new CourseController.
     *
     * @param courseService The service managing courses.
     */
    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    /**
     * Gives the list of all courses.
     *
     * @return The list of all courses.
     */
    @GetMapping("/all")
    @Operation(description = "Gives the list of all courses managed by the application.")
    public List<CourseDTO> getAllCourses() {
        List<Course> courses = courseService.findAll();
        return courses.stream().map(mapper::toDTO).toList();
    }

    /**
     * Creates a new course.
     *
     * @param course The course to create.
     *
     * @return The created course.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(description = "Creates a new course in the application.")
    public CourseDTO createCourse(@Valid @RequestBody CourseDTO course) {
        Course courseEntity = mapper.fromDTO(course);
        Course createdCourse = courseService.create(courseEntity);
        return mapper.toDTO(createdCourse);
    }

    /**
     * Deletes a course from the application.
     *
     * @param id The identifier of the course to delete.
     */
    @DeleteMapping("/{id}")
    @Operation(description = "Deletes a course from the application.")
    public void deleteCourse(@PathVariable long id) {
        if (!courseService.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

}
