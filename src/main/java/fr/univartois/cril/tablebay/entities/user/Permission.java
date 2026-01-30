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

/**
 * The Permission enumeration lists the different permissions a user of the TableBay
 * application can have, depending on their role.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public enum Permission {

    /**
     * The permission required to create a new user.
     */
    CREATE_USER,

    /**
     * The permission required to assign a new role to a user.
     * A user cannot assign a higher role than theirs.
     */
    ASSIGN_USER_ROLE,

    /**
     * The permission required to create a calendar week.
     */
    CREATE_CALENDAR_WEEK,

    /**
     * The permission required to edit the constraints on a calendar week.
     */
    EDIT_CALENDAR_WEEK,

    /**
     * The permission required to read the constraints on a calendar week.
     */
    READ_CALENDAR_WEEK,

    /**
     * The permission required to create a teacher.
     */
    CREATE_TEACHER,

    /**
     * The permission required to assign a teacher to a course.
     */
    ASSIGN_TEACHER,

    /**
     * The permission required to edit the constraints of a teacher.
     * Only the user's constraints are editable.
     */
    EDIT_TEACHER,

    /**
     * The permission required to read the constraints of a teacher.
     * Only the user's constraints are readable.
     */
    READ_TEACHER,

    /**
     * The permission required to read the constraints of any teacher.
     * All teachers are readable.
     */
    READ_ANY_TEACHER,

    /**
     * The permission required to create a course.
     */
    CREATE_COURSE,

    /**
     * The permission required to edit the constraints on a course.
     * Only courses for which the user is responsible for are editable.
     */
    EDIT_COURSE,

    /**
     * The permission required to read the constraints on a course.
     * Only courses for which the user is responsible for are readable.
     */
    READ_COURSE,

    /**
     * The permission required to read the constraints on any course.
     * All courses are readable.
     */
    READ_ANY_COURSE,

    /**
     * The permission required to create a room.
     */
    CREATE_ROOM,

    /**
     * The permission required to edit a room.
     */
    EDIT_ROOM,

    /**
     * The permission required to read a room.
     */
    READ_ROOM,

    /**
     * The permission required to create a student group.
     */
    CREATE_STUDENT_GROUP,

    /**
     * The permission required to edit a student group.
     */
    EDIT_STUDENT_GROUP,

    /**
     * The permission required to read a student group.
     */
    READ_STUDENT_GROUP,

    /**
     * The permission required to generate the timetable for a week.
     */
    GENERATE_TIMETABLE,

    /**
     * The permission required to lock a timetable for a week, to disallow its
     * regeneration.
     */
    LOCK_TIMETABLE,

    /**
     * The permission required to read a time table for a week.
     */
    READ_TIMETABLE;

    /**
     * Gives the name of this permission, as used in the application.
     *
     * @return The name of this permission.
     */
    public String getPermissionName() {
        return name();
    }

}
