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

package fr.univartois.cril.tablebay.services.course;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import fr.univartois.cril.tablebay.entities.course.CoursePart;
import fr.univartois.cril.tablebay.repositories.course.CoursePartRepository;

/**
 * The CoursePartService is the service for dealing with {@link CoursePart} entities.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Service
public class CoursePartService {

    /**
     * The course part repository used to retrieve course part information from the
     * database.
     */
    private final CoursePartRepository coursePartRepository;

    /**
     * Creates a new CoursePartService.
     *
     * @param coursePartRepository The course part repository used to retrieve course part
     *        information from the database.
     */
    public CoursePartService(CoursePartRepository coursePartRepository) {
        this.coursePartRepository = coursePartRepository;
    }

    /**
     * Creates a new course part in the database.
     *
     * @param coursePart The course part to create.
     *
     * @return The created course part.
     */
    public CoursePart create(CoursePart coursePart) {
        return coursePartRepository.save(coursePart);
    }

    /**
     * Retrieves all course parts from the database.
     *
     * @return The list of all course parts.
     */
    public List<CoursePart> findAll() {
        return coursePartRepository.findAll();
    }

    /**
     * Retrieves a course part by its identifier.
     *
     * @param id The identifier of the course part to retrieve.
     *
     * @return The course part with the given identifier, if it exists.
     */
    public Optional<CoursePart> findById(long id) {
        return coursePartRepository.findById(id);
    }

    /**
     * Deletes a course part from the database.
     *
     * @param id The id of the course part to delete.
     *
     * @return Whether the deletion was successful.
     */
    public boolean delete(long id) {
        if (coursePartRepository.existsById(id)) {
            coursePartRepository.deleteById(id);
            return true;
        }

        return false;
    }

}
