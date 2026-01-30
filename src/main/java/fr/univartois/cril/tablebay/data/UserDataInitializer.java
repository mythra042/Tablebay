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

package fr.univartois.cril.tablebay.data;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import fr.univartois.cril.tablebay.entities.user.Role;
import fr.univartois.cril.tablebay.entities.user.User;
import fr.univartois.cril.tablebay.services.user.UserService;

/**
 * The UserDataInitializer is a data initializer that is run when TableBay is starting up
 * to ensure a user with administration privileges exists in the database.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Component
public class UserDataInitializer implements CommandLineRunner {

    /**
     * The logger used to log data initialization.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(UserDataInitializer.class);

    /**
     * The service managing users.
     */
    private final UserService userService;

    /**
     * The username of the administration user to create.
     */
    @Value("${app.admin.username}")
    private String adminUsername;

    /**
     * The password of the administration user to create.
     */
    @Value("${app.admin.password}")
    private String adminPassword;

    /**
     * Creates a new UserDataInitializer.
     *
     * @param userService The service for accessing user data.
     */
    public UserDataInitializer(UserService userService) {
        this.userService = userService;
    }

    /*
     * (non-Javadoc)
     *
     * @see org.springframework.boot.CommandLineRunner#run(java.lang.String[])
     */
    @Override
    public void run(String... args) {
        // Creating the user.
        var admin = new User();
        admin.setUsername(adminUsername);
        admin.setPassword(adminPassword);
        admin.setRole(Role.HEAD_OF_DEPARTMENT);

        // Saving the user if they do not exist yet.
        if (userService.create(admin).isPresent()) {
            LOGGER.info("Admin user successfully created");
        } else {
            LOGGER.info("Admin user already exists");
        }
    }

}
