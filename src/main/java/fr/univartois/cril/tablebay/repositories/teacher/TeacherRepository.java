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

package fr.univartois.cril.tablebay.repositories.teacher;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.univartois.cril.tablebay.entities.teacher.Teacher;

/**
 * The TeacherRepository is the repository for dealing with the persistence of
 * {@link Teacher} entities.
 *
 * @author Hugo Gibaszek
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    /**
     * Retrieves a teacher by their e-mail.
     *
     * @param email The e-mail of the teacher to retrieve.
     *
     * @return The teacher with the given e-mail, or {@link Optional#empty()} if no such
     *         teacher exists.
     */
    Optional<Teacher> findByEmail(String email);

}
