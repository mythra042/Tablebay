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
import org.springframework.transaction.annotation.Transactional;

import fr.univartois.cril.tablebay.entities.course.Course;
import fr.univartois.cril.tablebay.repositories.course.CourseRepository;

/**
 * The CourseService is the service for dealing with {@link Course} entities.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Service
public class CourseService {

    /**
     * The course repository used to retrieve course information from the database.
     */
    private final CourseRepository courseRepository;

    /**
     * Creates a new CourseService.
     *
     * @param courseRepository The course repository used to retrieve course information
     *        from the database.
     */
    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    /**
     * Creates a new course in the database.
     *
     * @param course The course to create.
     *
     * @return The created course.
     */
    public Course create(Course course) {
        return courseRepository.save(course);
    }

    /**
     * Retrieves all courses from the database.
     *
     * @return The list of all courses.
     */
    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    /**
     * Retrieves a course by its identifier.
     *
     * @param id The identifier of the course to retrieve.
     *
     * @return The course with the given identifier, or {@link Optional#empty()} if it
     *         does not exist.
     */
    public Optional<Course> findById(long id) {
        return courseRepository.findById(id);
    }

    /**
     * Deletes a course from the database.
     *
     * @param id The id of the course to delete.
     *
     * @return Whether the deletion was successful.
     */
    @Transactional
    public boolean delete(long id) {
        if (courseRepository.existsById(id)) {
            courseRepository.deleteById(id);
            return true;
        }
        return false;
    }

}
