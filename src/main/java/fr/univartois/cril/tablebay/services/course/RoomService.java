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

import fr.univartois.cril.tablebay.entities.course.Room;
import fr.univartois.cril.tablebay.repositories.course.RoomRepository;

/**
 * The RoomService is the service for dealing with {@link Room} entities.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Service
public class RoomService {

    /**
     * The room repository used to retrieve room information from the database.
     */
    private final RoomRepository roomRepository;

    /**
     * Creates a new RoomService.
     *
     * @param roomRepository The room repository used to retrieve room information from
     *        the database.
     */
    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    /**
     * Creates a new room in the database.
     *
     * @param room The room to create.
     *
     * @return The created room.
     */
    public Room create(Room room) {
        return roomRepository.save(room);
    }

    /**
     * Retrieves all rooms from the database.
     *
     * @return The list of all rooms.
     */
    public List<Room> findAll() {
        return roomRepository.findAll();
    }

    /**
     * Retrieves a room by its identifier.
     *
     * @param id The identifier of the room to retrieve.
     *
     * @return The room with the given identifier, if it exists.
     */
    public Optional<Room> findById(long id) {
        return roomRepository.findById(id);
    }

    /**
     * Deletes a room from the database.
     *
     * @param id The id of the room to delete.
     *
     * @return Whether the deletion was successful.
     */
    public boolean delete(long id) {
        if (roomRepository.existsById(id)) {
            roomRepository.deleteById(id);
            return true;
        }

        return false;
    }

}
