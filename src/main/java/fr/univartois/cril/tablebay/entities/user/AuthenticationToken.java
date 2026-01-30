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

package fr.univartois.cril.tablebay.entities.user;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * The AuthenticationToken represents a JSON Web Token used by a user to authenticate
 * oneself in the application.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Entity
public class AuthenticationToken {

    /**
     * The token string identifying the user.
     */
    @Id
    private String tokenString;

    /**
     * Creates a new AuthenticationToken.
     */
    public AuthenticationToken() {
        // Nothing to do: default constructor for JPA.
    }

    /**
     * Creates a new AuthenticationToken.
     *
     * @param tokenString The token string identifying the user.
     */
    public AuthenticationToken(String tokenString) {
        this.tokenString = tokenString;
    }

    /**
     * Sets the token string identifying the user.
     *
     * @param tokenString The token string to set.
     */
    public void setTokenString(String tokenString) {
        this.tokenString = tokenString;
    }

    /**
     * Gives the token string identifying the user.
     *
     * @return The token string identifying the user.
     */
    public String getTokenString() {
        return tokenString;
    }

}
