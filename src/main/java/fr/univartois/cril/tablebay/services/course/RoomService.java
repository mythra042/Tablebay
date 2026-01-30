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

package fr.univartois.cril.tablebay.services.course;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
     * Creates a new room in the database, if it does not exist yet.
     * The room is considered to already exist if a room with the same name is in the
     * database.
     *
     * @param room The room to create.
     *
     * @return The created room, or {@link Optional#empty()} if the room already exists.
     */
    @Transactional
    public Optional<Room> create(Room room) {
        if (roomRepository.findByName(room.getName()).isPresent()) {
            return Optional.empty();
        }
        return Optional.of(roomRepository.save(room));
    }

    /**
     * Updates an existing room.
     *
     * @param room The room to update.
     *
     * @return Whether the room was updated (i.e., whether the room exists in the
     *         database).
     */
    @Transactional
    public boolean update(Room room) {
        if (roomRepository.existsById(room.getId())) {
            roomRepository.save(room);
            return true;
        }
        return false;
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
     * @return The room with the given identifier, or {@link Optional#empty()} if it does
     *         not exist.
     */
    public Optional<Room> findById(long id) {
        return roomRepository.findById(id);
    }

    /**
     * Deletes a room from the database.
     *
     * @param id The identifier of the room to delete.
     *
     * @return Whether the deletion was successful, (i.e., whether the room exists in the
     *         database before invoking this method).
     */
    @Transactional
    public boolean delete(long id) {
        if (roomRepository.existsById(id)) {
            roomRepository.deleteById(id);
            return true;
        }
        return false;
    }

}
