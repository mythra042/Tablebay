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

package fr.univartois.cril.tablebay.mappers.course;

import org.springframework.stereotype.Component;

import fr.univartois.cril.tablebay.entities.course.Course;
import fr.univartois.cril.tablebay.services.course.CourseService;

/**
 * The CourseIdMapper is the mapper class for mapping a {@link Course} to its identifier
 * and vice-versa.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Component
public class CourseIdMapper {

    /**
     * The course service used to retrieve a course by its identifier.
     */
    private CourseService courseService;

    /**
     * Creates a new CourseIdMapper.
     *
     * @param courseService The course service used to retrieve a course by its
     *        identifier.
     */
    public CourseIdMapper(CourseService courseService) {
        this.courseService = courseService;
    }

    /**
     * Maps an identifier to a {@link Course}.
     *
     * @param id The identifier to map.
     *
     * @return The course with the given identifier, or {@code null} if no course has
     *         the given identifier.
     */
    public Course fromId(long id) {
        return courseService.findById(id).orElse(null);
    }

    /**
     * Maps a {@link Course} to its identifier.
     *
     * @param course The course to map.
     *
     * @return The identifier of the given course, or {@code -1} if the course is
     *         {@code null}.
     */
    public long toId(Course course) {
        if (course == null) {
            return -1;
        }
        return course.getId();
    }

}
