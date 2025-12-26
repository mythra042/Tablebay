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

import fr.univartois.cril.tablebay.entities.course.Room;
import fr.univartois.cril.tablebay.services.course.RoomService;

/**
 * The RoomIdMapper is the mapper class for mapping a {@link Room} to its identifier and
 * vice-versa.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Component
public class RoomIdMapper {

    /**
     * The room service used to retrieve a room by its identifier.
     */
    private RoomService roomService;

    /**
     * Creates a new RoomIdMapper.
     *
     * @param roomService The room service used to retrieve a room by its identifier.
     */
    public RoomIdMapper(RoomService roomService) {
        this.roomService = roomService;
    }

    /**
     * Maps an identifier to a {@link Room}.
     *
     * @param id The identifier to map.
     *
     * @return The room with the given identifier, or {@code null} if no room has
     *         the given identifier.
     */
    public Room fromId(long id) {
        return roomService.findById(id).orElse(null);
    }

    /**
     * Maps a {@link Room} to its identifier.
     *
     * @param room The room to map.
     *
     * @return The identifier of the given room, or {@code -1} if the room is
     *         {@code null}.
     */
    public long toId(Room room) {
        if (room == null) {
            return -1;
        }
        return room.getId();
    }

}
