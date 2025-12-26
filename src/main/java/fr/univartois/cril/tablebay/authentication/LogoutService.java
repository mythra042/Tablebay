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

package fr.univartois.cril.tablebay.authentication;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Service;

import fr.univartois.cril.tablebay.repositories.user.AuthenticationTokenRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * The LogoutService allows a user to log out of the application.
 * This service invalidates an authentication token by removing it from the database.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Service
public class LogoutService implements LogoutHandler {

    /**
     * The authentication repository used to retrieve tokens from the database.
     */
    private AuthenticationTokenRepository authenticationTokenRepository;

    /**
     * Creates a new LogoutService.
     *
     * @param authenticationTokenRepository The authentication repository used to retrieve
     *        tokens from the database.
     */
    public LogoutService(AuthenticationTokenRepository authenticationTokenRepository) {
        this.authenticationTokenRepository = authenticationTokenRepository;
    }

    /*
     * (non-Javadoc)
     *
     * @see
     * org.springframework.security.web.authentication.logout.LogoutHandler#logout(jakarta
     * .servlet.http.HttpServletRequest, jakarta.servlet.http.HttpServletResponse,
     * org.springframework.security.core.Authentication)
     */
    @Override
    public void logout(HttpServletRequest request,
            HttpServletResponse response, Authentication authentication) {
        // Retrieving the user's token.
        var authHeader = request.getHeader("Authorization");
        if ((authHeader == null) || (!authHeader.startsWith("Bearer "))) {
            // The user is not authenticated, or not using JWT.
            return;
        }

        // Looking for the token in the database.
        var jwt = authHeader.substring(7);
        var token = authenticationTokenRepository.findById(jwt);

        if (token.isPresent()) {
            // The token expires: it is removed from the database.
            authenticationTokenRepository.delete(token.get());
        }
    }

}
