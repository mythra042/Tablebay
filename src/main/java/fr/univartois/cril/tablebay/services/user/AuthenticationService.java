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

package fr.univartois.cril.tablebay.services.user;

import java.util.Optional;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import fr.univartois.cril.tablebay.dtos.user.LogInUserDTO;
import fr.univartois.cril.tablebay.entities.user.User;
import fr.univartois.cril.tablebay.repositories.user.UserRepository;

/**
 * The AuthenticationService is the service for authenticating users when they log into
 * the application.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Service
public class AuthenticationService {

    /**
     * The user repository used to retrieve user information from the database.
     */
    private UserRepository userRepository;

    /**
     * The authentication manager used to authenticate users.
     */
    private AuthenticationManager authenticationManager;

    /**
     * Creates a new AuthenticationService.
     *
     * @param userRepository The user repository used to retrieve user information from
     *        the database.
     * @param authenticationManager The authentication manager used to authenticate users.
     */
    public AuthenticationService(UserRepository userRepository, AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Tries to authenticate the user based on the provided credentials.
     *
     * @param login The user's credentials.
     *
     * @return The user that tries to login, or {@link Optional#empty()} if they do not exist.
     */
    public Optional<User> authenticate(LogInUserDTO login) {
        var credentials = new UsernamePasswordAuthenticationToken(login.username(), login.password());
        authenticationManager.authenticate(credentials);
        return userRepository.findByUsername(login.username());
    }

}
