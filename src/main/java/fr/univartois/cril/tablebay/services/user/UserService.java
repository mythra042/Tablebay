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

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.univartois.cril.tablebay.entities.user.User;
import fr.univartois.cril.tablebay.repositories.user.UserRepository;

/**
 * The UserService is the service for dealing with {@link User} entities.
 * It is in particular responsible for managing user information related to their
 * authentication.
 *
 * @author Hugo Gibaszek
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Service
public class UserService implements UserDetailsService {

    /**
     * The user repository used to retrieve user information from the database.
     */
    private final UserRepository userRepository;

    /**
     * The password encoder used to encode user passwords.
     */
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates a new UserService.
     *
     * @param userRepository The user repository used to retrieve user information from
     *        the database.
     * @param passwordEncoder The password encoder used to encode user passwords.
     */
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates a new user in the database, if they do not exist yet.
     * The user is considered to already exist if a user with the same name is in the
     * database.
     *
     * @param user The user to create.
     *
     * @return The created user, or {@link Optional#empty()} if the user already exists.
     */
    @Transactional
    public Optional<User> create(User user) {
        if (userRepository.findByUsername(user.getUsername()).isEmpty()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            return Optional.of(userRepository.save(user));
        }
        return Optional.empty();
    }

    /*
     * (non-Javadoc)
     *
     * @see
     * org.springframework.security.core.userdetails.UserDetailsService#loadUserByUsername
     * (java.lang.String)
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));
    }

    /**
     * Deletes a user from the database.
     *
     * @param id The identifier of the user to delete.
     *
     * @return Whether the deletion was successful, (i.e., whether the user exists in the
     *         database before invoking this method).
     */
    @Transactional
    public boolean delete(long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return true;
        }
        return false;
    }

}
