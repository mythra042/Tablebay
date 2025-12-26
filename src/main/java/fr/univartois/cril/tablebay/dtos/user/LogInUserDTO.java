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

package fr.univartois.cril.tablebay.dtos.user;

import fr.univartois.cril.tablebay.entities.user.User;
import jakarta.validation.constraints.NotBlank;

/**
 * The LogInUserDTO is a data transfer object for the {@link User} entity.
 * This DTO is exclusively used to log a user into the application.
 *
 * @param username The name of the user.
 * @param password The password of the user.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public record LogInUserDTO(

        @NotBlank String username,

        @NotBlank String password) {

    // Nothing to do: no additional logic required.

}
