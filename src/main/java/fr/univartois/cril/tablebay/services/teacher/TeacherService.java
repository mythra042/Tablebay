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

package fr.univartois.cril.tablebay.services.teacher;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.univartois.cril.tablebay.entities.teacher.Teacher;
import fr.univartois.cril.tablebay.repositories.teacher.TeacherRepository;

/**
 * The TeacherService is the service for dealing with {@link Teacher} entities.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Service
public class TeacherService {

    /**
     * The teacher repository used to retrieve teacher information from the database.
     */
    private final TeacherRepository teacherRepository;

    /**
     * Creates a new TeacherService.
     *
     * @param teacherRepository The teacher repository used to retrieve teacher
     *        information from the database.
     */
    public TeacherService(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    /**
     * Creates a new teacher in the database, if they do not exist yet.
     * The teacher is considered to already exist if a teacher with the same e-mail is in
     * the database.
     *
     * @param teacher The teacher to create.
     *
     * @return The created teacher, or {@link Optional#empty()} if the teacher already
     *         exists.
     */
    @Transactional
    public Optional<Teacher> create(Teacher teacher) {
        if (teacherRepository.findByEmail(teacher.getEmail()).isEmpty()) {
            return Optional.of(teacherRepository.save(teacher));
        }
        return Optional.empty();
    }

    /**
     * Retrieves all teachers from the database.
     *
     * @return The list of all teachers.
     */
    public List<Teacher> findAll() {
        return teacherRepository.findAll();
    }

    /**
     * Retrieves a teacher by their identifier.
     *
     * @param id The identifier of the teacher to retrieve.
     *
     * @return The teacher with the given identifier, if they exist.
     */
    public Optional<Teacher> findById(long id) {
        return teacherRepository.findById(id);
    }

    /**
     * Deletes a teacher from the database.
     *
     * @param id The id of the teacher to delete.
     *
     * @return Whether the deletion was successful.
     */
    @Transactional
    public boolean delete(long id) {
        if (teacherRepository.existsById(id)) {
            teacherRepository.deleteById(id);
            return true;
        }
        return false;
    }

}
