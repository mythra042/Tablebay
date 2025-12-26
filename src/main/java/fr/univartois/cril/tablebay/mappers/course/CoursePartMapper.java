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

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import fr.univartois.cril.tablebay.dtos.course.CoursePartDTO;
import fr.univartois.cril.tablebay.entities.course.CoursePart;
import fr.univartois.cril.tablebay.mappers.teacher.TeacherIdMapper;

/**
 * The CoursePartMapper is the mapper interface mapping together {@link CoursePart}
 * instances and {@link CoursePartDTO} instances.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Mapper(componentModel = "spring", uses = { CourseIdMapper.class, TeacherIdMapper.class, StudentGroupIdMapper.class })
public interface CoursePartMapper {

    /**
     * Maps a {@link CoursePart} entity to a {@link CoursePartDTO}.
     *
     * @param coursePart The {@link CoursePart} entity to map.
     *
     * @return The mapped {@link CoursePartDTO}.
     */
    @Mapping(target = "courseId", source = "course")
    @Mapping(target = "teacherId", source = "teacher")
    @Mapping(target = "groupId", source = "group")
    CoursePartDTO toDTO(CoursePart coursePart);

    /**
     * Maps a {@link CoursePartDTO} to a {@link CoursePart} entity.
     *
     * @param coursePartDto The {@link CoursePartDTO} to map.
     *
     * @return The mapped {@link CoursePart} entity.
     */
    @Mapping(target = "course", source = "courseId")
    @Mapping(target = "teacher", source = "teacherId")
    @Mapping(target = "group", source = "groupId")
    CoursePart fromDTO(CoursePartDTO coursePartDto);

}
