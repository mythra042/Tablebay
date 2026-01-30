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

package fr.univartois.cril.tablebay.mappers.user;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import fr.univartois.cril.tablebay.dtos.user.CreateUserDTO;
import fr.univartois.cril.tablebay.dtos.user.UserDTO;
import fr.univartois.cril.tablebay.entities.user.User;
import fr.univartois.cril.tablebay.mappers.teacher.TeacherIdMapper;

/**
 * The UserMapper is the mapper interface mapping together {@link User} instances and
 * {@link CreateUserDTO} or {@link UserDTO} instances.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Mapper(componentModel = "spring", uses = TeacherIdMapper.class)
public interface UserMapper {

    /**
     * Maps a {@link User} entity to a {@link UserDTO}.
     *
     * @param user The {@link User} entity to map.
     *
     * @return The mapped {@link UserDTO}.
     */
    @Mapping(target = "teacherId", source = "teacher")
    UserDTO toDTO(User user);

    /**
     * Maps a {@link UserDTO} to a {@link User} entity.
     *
     * @param userDTO The {@link UserDTO} to map.
     *
     * @return The mapped {@link User} entity.
     */
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    @Mapping(target = "teacher", source = "teacherId")
    User fromDTO(UserDTO userDTO);

    /**
     * Maps a {@link CreateUserDTO} to a {@link User} entity.
     *
     * @param createUserDTO The {@link CreateUserDTO} to map.
     *
     * @return The mapped {@link User} entity.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    @Mapping(target = "teacher", source = "teacherId")
    User fromCreateDTO(CreateUserDTO createUserDTO);

}
