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

package fr.univartois.cril.tablebay.controllers.course;

import java.util.List;

import org.mapstruct.factory.Mappers;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fr.univartois.cril.tablebay.dtos.course.RoomDTO;
import fr.univartois.cril.tablebay.entities.course.Room;
import fr.univartois.cril.tablebay.mappers.course.RoomMapper;
import fr.univartois.cril.tablebay.services.course.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

/**
 * The RoomController is a REST controller that exposes the management of rooms.
 *
 * @author Hugo Gibaszek
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@RestController
@RequestMapping("/api/room")
public class RoomController {

    /**
     * The service managing rooms.
     */
    private final RoomService roomService;

    /**
     * The mapper for rooms.
     */
    private final RoomMapper mapper = Mappers.getMapper(RoomMapper.class);

    /**
     * Creates a new RoomController.
     *
     * @param roomService The service managing rooms.
     */
    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    /**
     * Gives the list of all rooms.
     *
     * @return The list of all rooms.
     */
    @GetMapping("/all")
    @Operation(description = "Gives the list of all rooms managed by the application.")
    public List<RoomDTO> getAllRooms() {
        List<Room> rooms = roomService.findAll();
        return rooms.stream().map(mapper::toDTO).toList();
    }

    /**
     * Creates a new room.
     *
     * @param room The room to create.
     *
     * @return The created room.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(description = "Creates a new room in the application.")
    public RoomDTO createRoom(@Valid @RequestBody RoomDTO room) {
        Room roomEntity = mapper.fromDTO(room);
        Room createdRoom = roomService.create(roomEntity);
        return mapper.toDTO(createdRoom);
    }

    /**
     * Deletes a room from the application.
     *
     * @param id The identifier of the room to delete.
     */
    @DeleteMapping("/{id}")
    @Operation(description = "Deletes a room from the application.")
    public void deleteRoom(@PathVariable long id) {
        if (!roomService.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

}
