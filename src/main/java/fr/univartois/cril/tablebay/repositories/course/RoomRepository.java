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

package fr.univartois.cril.tablebay.repositories.course;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import fr.univartois.cril.tablebay.entities.course.CourseType;
import fr.univartois.cril.tablebay.entities.course.Room;

/**
 * The RoomRepository is the repository for dealing with the persistence of {@link Room}
 * entities.
 *
 * @author Hugo Gibaszek
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public interface RoomRepository extends JpaRepository<Room, Long> {

    /**
     * Retrieves the room with the given name.
     *
     * @param name The name of the room to retrieve.
     *
     * @return The room with the given name, or {@link Optional#empty()} if no such room
     *         exists.
     */
    Optional<Room> findByName(String name);

    /**
     * Retrieves the rooms in which a group of students with the given size can attend a
     * course of the given type.
     *
     * @param size The size of the group of students.
     * @param type The type of the course.
     *
     * @return The list of compatible rooms.
     */
    @Query("SELECT r FROM Room r WHERE r.capacity >= :size AND :type MEMBER OF r.compatibleCourseTypes")
    List<Room> findByCapacityAndType(@Param("size") int size, @Param("type") CourseType type);

}
