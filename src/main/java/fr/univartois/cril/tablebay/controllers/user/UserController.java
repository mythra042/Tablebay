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

package fr.univartois.cril.tablebay.controllers.user;

import java.security.Principal;

import org.mapstruct.factory.Mappers;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.univartois.cril.tablebay.dtos.user.UserDTO;
import fr.univartois.cril.tablebay.entities.user.User;
import fr.univartois.cril.tablebay.mappers.user.UserMapper;
import io.swagger.v3.oas.annotations.Operation;

/**
 * The UserController is a REST controller that allows users to access their profile data.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@RestController
@RequestMapping("/user")
public class UserController {

    /**
     * The mapper for users.
     */
    private UserMapper mapper = Mappers.getMapper(UserMapper.class);

    /**
     * Gives the information about the user that is currently connected.
     *
     * @param connectedUser The currently connected user.
     *
     * @return The user's profile data.
     */
    @GetMapping("/me")
    @Operation(description = "Gives the profile data of the current user.")
    public UserDTO getProfileData(Principal connectedUser) {
        User user = (User) ((UsernamePasswordAuthenticationToken) connectedUser).getPrincipal();
        return mapper.toDTO(user);
    }

}
