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

package fr.univartois.cril.tablebay.controllers.user;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.univartois.cril.tablebay.dtos.user.CreateUserDTO;
import fr.univartois.cril.tablebay.dtos.user.UserDTO;
import fr.univartois.cril.tablebay.entities.user.Role;
import fr.univartois.cril.tablebay.entities.user.User;
import fr.univartois.cril.tablebay.mappers.user.UserMapper;
import fr.univartois.cril.tablebay.services.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;

/**
 * The UserController is a REST controller that exposes the management of users.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    /**
     * The service managing users.
     */
    private UserService userService;

    /**
     * The mapper for users.
     */
    private UserMapper mapper;

    /**
     * Creates a new UserController.
     *
     * @param userService The service managing users.
     * @param mapper The mapper for users.
     */
    public UserController(UserService userService, UserMapper mapper) {
        this.userService = userService;
        this.mapper = mapper;
    }

    /**
     * Creates a new user.
     *
     * @param user The user to create.
     *
     * @return The response with the appropriate status, depending on the success of the
     *         creation.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(description = "Creates a new user in the application.")
    @ApiResponse(responseCode = "201", description = "User has been succesfully created.")
    @ApiResponse(responseCode = "400", description = "User data is invalid.")
    @ApiResponse(responseCode = "409", description = "User already exists.")
    public ResponseEntity<Void> createUser(@Valid @RequestBody CreateUserDTO user) {
        // Ensuring that the two passwords are the same.
        if (!user.password().equals(user.confirmPassword())) {
            return ResponseEntity.badRequest().build();
        }

        // Creating the user with the appropriate role.
        var userEntity = mapper.fromCreateDTO(user);
        if (user.teacherId() == null) {
            userEntity.setRole(Role.VISITOR);
        } else {
            userEntity.setRole(Role.TEACHER);
        }

        // Creating the user in the database, if they do not exist.
        if (userService.create(userEntity).isPresent()) {
            return ResponseEntity.status(HttpStatus.CREATED).build();
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).build();
    }

    /**
     * Gives the information about the user that is currently connected.
     *
     * @param connectedUser The currently connected user.
     *
     * @return The user's profile data.
     */
    @GetMapping("/me")
    @Operation(description = "Gives the profile data of the current user.")
    @ApiResponse(responseCode = "200", description = "This request always succeeds for connected users.")
    public UserDTO getProfileData(Principal connectedUser) {
        User user = (User) ((UsernamePasswordAuthenticationToken) connectedUser).getPrincipal();
        return mapper.toDTO(user);
    }

}
