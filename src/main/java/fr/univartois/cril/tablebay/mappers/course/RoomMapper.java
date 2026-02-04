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

import fr.univartois.cril.tablebay.dtos.course.CreateRoomDTO;
import fr.univartois.cril.tablebay.dtos.course.RoomDTO;
import fr.univartois.cril.tablebay.entities.course.Room;

/**
 * The RoomMapper is the mapper interface mapping together {@link Room} instances and
 * {@link CreateRoomDTO} or {@link RoomDTO} instances.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Mapper(componentModel = "spring")
public interface RoomMapper {

    /**
     * Maps a {@link Room} entity to a {@link RoomDTO}.
     *
     * @param room The {@link Room} entity to map.
     *
     * @return The mapped {@link RoomDTO}.
     */
    RoomDTO toDTO(Room room);

    /**
     * Maps a {@link RoomDTO} to a {@link Room} entity.
     *
     * @param roomDto The {@link RoomDTO} to map.
     *
     * @return The mapped {@link Room} entity.
     */
    Room fromDTO(RoomDTO roomDto);

    /**
     * Maps a {@link CreateRoomDTO} to a {@link Room} entity.
     *
     * @param createRoomDTO The {@link CreateRoomDTO} to map.
     *
     * @return The mapped {@link Room} entity.
     */
    @Mapping(target = "id", ignore = true)
    Room fromCreateDTO(CreateRoomDTO createRoomDTO);

}
