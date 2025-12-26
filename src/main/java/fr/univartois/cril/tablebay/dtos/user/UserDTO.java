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
import jakarta.validation.constraints.PositiveOrZero;

/**
 * The UserDTO is a data transfer object for the {@link User} entity.
 * This DTO is used when retrieving user information from the client side.
 *
 * @param id The unique identifier of the user (if set).
 * @param username The name of the user (used for login).
 * @param teacherId The identifier of the associated teacher (if any).
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public record UserDTO(

        @PositiveOrZero long id,

        @NotBlank String username,

        long teacherId) {

    // Nothing to do: no additional logic required.

}
