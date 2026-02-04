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

import fr.univartois.cril.tablebay.entities.course.CoursePartConstraints;
import fr.univartois.cril.tablebay.entities.week.CalendarWeek;
import fr.univartois.cril.tablebay.repositories.course.CoursePartConstraintsRepository;

/**
 * The CoursePartConstraintsService is the service for dealing with
 * {@link CoursePartConstraints} entities.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Service
public class CoursePartConstraintsService {

    /**
     * The course part constraints repository used to retrieve course part constraints
     * from the database.
     */
    private final CoursePartConstraintsRepository coursePartConstraintsRepository;

    /**
     * Creates a new CoursePartConstraintsService.
     *
     * @param coursePartConstraintsRepository The course part constraints repository used
     *        to retrieve course part constraints from the database.
     */
    public CoursePartConstraintsService(
            CoursePartConstraintsRepository coursePartConstraintsRepository) {
        this.coursePartConstraintsRepository = coursePartConstraintsRepository;
    }

    /**
     * Creates new course part constraints in the database.
     *
     * @param coursePartConstraints The course part constraints to create.
     *
     * @return The created course part constraints.
     */
    public CoursePartConstraints create(CoursePartConstraints coursePartConstraints) {
        return coursePartConstraintsRepository.save(coursePartConstraints);
    }

    /**
     * Retrieves all course part constraints from the database.
     *
     * @return The list of all course part constraints.
     */
    public List<CoursePartConstraints> findAll() {
        return coursePartConstraintsRepository.findAll();
    }

    /**
     * Retrieves the course part constraints with the given identifier.
     *
     * @param id The identifier to find the constraints for.of the constraints;
     *
     * @return The course part constraints with the given identifier.
     */
    public Optional<CoursePartConstraints> findById(long id) {
        return coursePartConstraintsRepository.findById(id);
    }

    /**
     * Retrieves the course part constraints for a given week.
     *
     * @param week The week to find the constraints for.
     *
     * @return The course part constraints for the given week.
     */
    public List<CoursePartConstraints> findByWeek(CalendarWeek week) {
        return coursePartConstraintsRepository.findByWeek(week);
    }

    /**
     * Deletes course part constraints from the database.
     *
     * @param id The id of the course part constraints to delete.
     *
     * @return Whether the deletion was successful.
     */
    public boolean delete(long id) {
        if (coursePartConstraintsRepository.existsById(id)) {
            coursePartConstraintsRepository.deleteById(id);
            return true;
        }

        return false;
    }

}
