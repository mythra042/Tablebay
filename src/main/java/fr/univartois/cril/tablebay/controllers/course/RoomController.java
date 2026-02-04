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

package fr.univartois.cril.tablebay.controllers.course;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fr.univartois.cril.tablebay.dtos.course.CreateRoomDTO;
import fr.univartois.cril.tablebay.dtos.course.RoomDTO;
import fr.univartois.cril.tablebay.mappers.course.RoomMapper;
import fr.univartois.cril.tablebay.services.course.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Rooms", description = "Manages the rooms in which the courses can be scheduled.")
public class RoomController {

    /**
     * The service managing rooms.
     */
    private final RoomService roomService;

    /**
     * The mapper for rooms.
     */
    private final RoomMapper roomMapper;

    /**
     * Creates a new RoomController.
     *
     * @param roomService The service managing rooms.
     * @param roomMapper The mapper for rooms.
     */
    public RoomController(RoomService roomService, RoomMapper roomMapper) {
        this.roomService = roomService;
        this.roomMapper = roomMapper;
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
    @ApiResponse(responseCode = "201", description = "The room has been succesfully created.")
    @ApiResponse(responseCode = "400", description = "The room is ill formed.")
    @ApiResponse(responseCode = "409", description = "The room already exists.")
    public RoomDTO createRoom(@Valid @RequestBody CreateRoomDTO room) {
        var roomEntity = roomMapper.fromCreateDTO(room);
        var createdRoom = roomService.create(roomEntity);
        if (createdRoom.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        return roomMapper.toDTO(createdRoom.get());
    }

    /**
     * Updates an existing room
     *
     * @param room The room to create.
     */
    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(description = "Creates a new room in the application.")
    @ApiResponse(responseCode = "204", description = "The room has been succesfully updated.")
    @ApiResponse(responseCode = "400", description = "The room is ill formed.")
    @ApiResponse(responseCode = "404", description = "The room does not exist.")
    public void updateRoom(@Valid @RequestBody RoomDTO room) {
        var roomEntity = roomMapper.fromDTO(room);
        if (!roomService.update(roomEntity)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Gives the list of all rooms.
     *
     * @return The list of all rooms.
     */
    @GetMapping("/all")
    @Operation(description = "Gives the list of all rooms managed by the application.")
    @ApiResponse(responseCode = "200", description = "This request always succeeds.")
    public List<RoomDTO> getAllRooms() {
        var rooms = roomService.findAll();
        return rooms.stream().map(roomMapper::toDTO).toList();
    }

    /**
     * Deletes a room from the application.
     *
     * @param id The identifier of the room to delete.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(description = "Deletes a room from the application.")
    @ApiResponse(responseCode = "204", description = "The room has been succesfully deleted.")
    @ApiResponse(responseCode = "400", description = "The identifier is not a valid integer.")
    @ApiResponse(responseCode = "404", description = "No room with the given identifier exists.")
    public void deleteRoom(
            @PathVariable
            @Parameter(description = "The identifier of the room to delete.", example = "2", required = true)
            long id) {
        if (!roomService.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

}
