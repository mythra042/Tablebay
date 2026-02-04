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

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import fr.univartois.cril.tablebay.dtos.course.CourseDTO;
import fr.univartois.cril.tablebay.dtos.course.CourseNameDTO;
import fr.univartois.cril.tablebay.dtos.course.CreateCourseDTO;
import fr.univartois.cril.tablebay.entities.course.Course;
import fr.univartois.cril.tablebay.mappers.teacher.TeacherIdMapper;

/**
 * The CourseMapper is the mapper interface mapping together {@link Course} instances and
 * {@link CourseDTO}, {@link CourseNameDTO} or {@link CreateCourseDTO} instances.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Mapper(componentModel = "spring", uses = TeacherIdMapper.class)
public interface CourseMapper {

    /**
     * Maps a {@link Course} entity to a {@link CourseDTO}.
     *
     * @param course The {@link Course} entity to map.
     *
     * @return The mapped {@link CourseDTO}.
     */
    @Mapping(target = "leaderId", source = "leader")
    CourseDTO toDTO(Course course);

    /**
     * Maps a {@link CourseDTO} to a {@link Course} entity.
     *
     * @param courseDTO The {@link CourseDTO} to map.
     *
     * @return The mapped {@link Course} entity.
     */
    @Mapping(target = "leader", source = "leaderId")
    Course fromDTO(CourseDTO courseDTO);

    /**
     * Maps a {@link Course} entity to a {@link CourseNameDTO}.
     *
     * @param course The {@link Course} entity to map.
     *
     * @return The mapped {@link CourseNameDTO}.
     */
    CourseNameDTO toNameDTO(Course course);

    /**
     * Maps a {@link CreateCourseDTO} to a {@link Course} entity.
     *
     * @param createCourseDTO The {@link CreateCourseDTO} to map.
     *
     * @return The mapped {@link Course} entity.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "leader", source = "leaderId")
    Course fromCreateDTO(CreateCourseDTO createCourseDTO);

}
