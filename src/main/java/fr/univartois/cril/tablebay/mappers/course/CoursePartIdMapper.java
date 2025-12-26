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

package fr.univartois.cril.tablebay.mappers.course;

import org.springframework.stereotype.Component;

import fr.univartois.cril.tablebay.entities.course.CoursePart;
import fr.univartois.cril.tablebay.services.course.CoursePartService;

/**
 * The CoursePartIdMapper is the mapper class for mapping a {@link CoursePart} to its
 * identifier and vice-versa.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Component
public class CoursePartIdMapper {

    /**
     * The course part service used to retrieve a course part by its identifier.
     */
    private CoursePartService coursePartService;

    /**
     * Creates a new CoursePartIdMapper.
     *
     * @param coursePartService The course part service used to retrieve a course
     *        part by its identifier.
     */
    public CoursePartIdMapper(CoursePartService coursePartService) {
        this.coursePartService = coursePartService;
    }

    /**
     * Maps an identifier to a {@link CoursePart}.
     *
     * @param id The identifier to map.
     *
     * @return The course part with the given identifier, or {@code null} if no course
     *         part has the given identifier.
     */
    public CoursePart fromId(long id) {
        return coursePartService.findById(id).orElse(null);
    }

    /**
     * Maps a {@link CoursePart} to its identifier.
     *
     * @param coursePart The course part to map.
     *
     * @return The identifier of the given course part, or {@code -1} if the course part
     *         is {@code null}.
     */
    public long toId(CoursePart coursePart) {
        if (coursePart == null) {
            return -1;
        }
        return coursePart.getId();
    }

}
