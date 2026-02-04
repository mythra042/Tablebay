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

import fr.univartois.cril.tablebay.dtos.course.CreateStudentGroupDTO;
import fr.univartois.cril.tablebay.dtos.course.StudentGroupDTO;
import fr.univartois.cril.tablebay.entities.course.StudentGroup;

/**
 * The StudentGroupMapper is the mapper interface mapping together {@link StudentGroup}
 * instances and {@link StudentGroupDTO} or {@link CreateStudentGroupDTO} instances.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Mapper(componentModel = "spring", uses = StudentGroupIdMapper.class)
public interface StudentGroupMapper {

    /**
     * Maps a {@link StudentGroup} entity to a {@link StudentGroupDTO}.
     *
     * @param studentGroup The {@link StudentGroup} entity to map.
     *
     * @return The mapped {@link StudentGroupDTO}.
     */
    @Mapping(target = "courseType", ignore = true)
    StudentGroupDTO toDTO(StudentGroup studentGroup);

    /**
     * Maps a {@link StudentGroupDTO} to a {@link StudentGroup} entity.
     *
     * @param studentGroupDTO The {@link StudentGroupDTO} to map.
     *
     * @return The mapped {@link StudentGroup} entity.
     */
    @Mapping(target = "allSubgroups", ignore = true)
    @Mapping(target = "parentGroup", ignore = true)
    @Mapping(target = "subgroups", ignore = true)
    @Mapping(target = "type", ignore = true)
    StudentGroup fromDTO(StudentGroupDTO studentGroupDTO);

    /**
     * Maps a {@link CreateStudentGroupDTO} to a {@link StudentGroup} entity.
     *
     * @param createStudentGroupDTO The {@link CreateStudentGroupDTO} to map.
     *
     * @return The mapped {@link StudentGroup} entity.
     */
    @Mapping(target = "allSubgroups", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "parentGroup", source = "parent")
    @Mapping(target = "subgroups", ignore = true)
    @Mapping(target = "type", ignore = true)
    StudentGroup fromCreateDTO(CreateStudentGroupDTO createStudentGroupDTO);

}
