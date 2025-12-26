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

import org.mapstruct.factory.Mappers;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fr.univartois.cril.tablebay.authentication.AuthenticationService;
import fr.univartois.cril.tablebay.authentication.JwtService;
import fr.univartois.cril.tablebay.dtos.user.AuthenticationTokenDTO;
import fr.univartois.cril.tablebay.dtos.user.CreateUserDTO;
import fr.univartois.cril.tablebay.dtos.user.LogInUserDTO;
import fr.univartois.cril.tablebay.mappers.user.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

/**
 * The AuthenticationController is a REST controller that allows users to register or to
 * log into the TableBay application.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    /**
     * The service managing user authentication.
     */
    private AuthenticationService authenticationService;

    /**
     * The service managing JSON Web Tokens.
     */
    private JwtService jwtService;

    /**
     * The mapper for users.
     */
    private UserMapper mapper = Mappers.getMapper(UserMapper.class);

    /**
     * Creates a new AuthenticationController.
     *
     * @param authenticationService The service managing user authentication.
     * @param jwtService The service managing JSON Web Tokens.
     */
    public AuthenticationController(AuthenticationService authenticationService,
            JwtService jwtService) {
        this.authenticationService = authenticationService;
        this.jwtService = jwtService;
    }

    /**
     * Registers and authenticates a new user in the application.
     *
     * @param newUser The user to create.
     *
     * @return The token the user will use to authenticate oneself.
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(description = "Registers and authenticates a new user in the application.")
    public AuthenticationTokenDTO register(@Valid @RequestBody CreateUserDTO newUser) {
        // Registering the user.
        var user = mapper.fromCreateDTO(newUser);
        user = authenticationService.register(user);

        // Authenticating the new user.
        authenticationService.authenticate(user);
        var tokenString = jwtService.generateToken(user);
        return new AuthenticationTokenDTO(tokenString);
    }

    /**
     * Logs a user into the application.
     *
     * @param credentials The credentials used by the user to log in.
     *
     * @return The token the user will use to authenticate oneself.
     */
    @PostMapping("/login")
    @Operation(description = "Registers a new user in the application.")
    public AuthenticationTokenDTO authenticate(@Valid @RequestBody LogInUserDTO credentials) {
        var user = authenticationService.authenticate(credentials.username(), credentials.password());

        if (user.isPresent()) {
            var tokenString = jwtService.generateToken(user.get());
            return new AuthenticationTokenDTO(tokenString);
        }

        throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

}
