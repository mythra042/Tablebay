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

import static fr.univartois.cril.tablebay.entities.user.Permission.ASSIGN_TEACHER;
import static fr.univartois.cril.tablebay.entities.user.Permission.ASSIGN_USER_ROLE;
import static fr.univartois.cril.tablebay.entities.user.Permission.CREATE_CALENDAR_WEEK;
import static fr.univartois.cril.tablebay.entities.user.Permission.CREATE_COURSE;
import static fr.univartois.cril.tablebay.entities.user.Permission.CREATE_ROOM;
import static fr.univartois.cril.tablebay.entities.user.Permission.CREATE_STUDENT_GROUP;
import static fr.univartois.cril.tablebay.entities.user.Permission.CREATE_TEACHER;
import static fr.univartois.cril.tablebay.entities.user.Permission.CREATE_USER;
import static fr.univartois.cril.tablebay.entities.user.Permission.EDIT_CALENDAR_WEEK;
import static fr.univartois.cril.tablebay.entities.user.Permission.EDIT_COURSE;
import static fr.univartois.cril.tablebay.entities.user.Permission.EDIT_ROOM;
import static fr.univartois.cril.tablebay.entities.user.Permission.EDIT_STUDENT_GROUP;
import static fr.univartois.cril.tablebay.entities.user.Permission.EDIT_TEACHER;
import static fr.univartois.cril.tablebay.entities.user.Permission.GENERATE_TIMETABLE;
import static fr.univartois.cril.tablebay.entities.user.Permission.LOCK_TIMETABLE;
import static fr.univartois.cril.tablebay.entities.user.Permission.READ_ANY_COURSE;
import static fr.univartois.cril.tablebay.entities.user.Permission.READ_ANY_TEACHER;
import static fr.univartois.cril.tablebay.entities.user.Permission.READ_CALENDAR_WEEK;
import static fr.univartois.cril.tablebay.entities.user.Permission.READ_COURSE;
import static fr.univartois.cril.tablebay.entities.user.Permission.READ_ROOM;
import static fr.univartois.cril.tablebay.entities.user.Permission.READ_STUDENT_GROUP;
import static fr.univartois.cril.tablebay.entities.user.Permission.READ_TEACHER;
import static fr.univartois.cril.tablebay.entities.user.Permission.READ_TIMETABLE;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

/**
 * The Role enumeration lists the different roles a user of the TableBay application can
 * have.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
public enum Role {

    /**
     * The role assigned to the head of the department.
     */
    HEAD_OF_DEPARTMENT(CREATE_USER, ASSIGN_USER_ROLE,
            CREATE_CALENDAR_WEEK, EDIT_CALENDAR_WEEK, READ_CALENDAR_WEEK,
            CREATE_TEACHER, ASSIGN_TEACHER, EDIT_TEACHER, READ_TEACHER, READ_ANY_TEACHER,
            CREATE_COURSE, EDIT_COURSE, READ_COURSE, READ_ANY_COURSE,
            CREATE_ROOM, EDIT_ROOM, READ_ROOM,
            CREATE_STUDENT_GROUP, EDIT_STUDENT_GROUP, READ_STUDENT_GROUP,
            GENERATE_TIMETABLE, LOCK_TIMETABLE, READ_TIMETABLE),

    /**
     * The role assigned to the one that is responsible for editing the timetables.
     */
    TIMETABLE_EDITOR(CREATE_USER, ASSIGN_USER_ROLE,
            CREATE_CALENDAR_WEEK, EDIT_CALENDAR_WEEK, READ_CALENDAR_WEEK,
            CREATE_TEACHER, ASSIGN_TEACHER, EDIT_TEACHER, READ_TEACHER, READ_ANY_TEACHER,
            CREATE_COURSE, EDIT_COURSE, READ_COURSE, READ_ANY_COURSE,
            CREATE_ROOM, EDIT_ROOM, READ_ROOM,
            CREATE_STUDENT_GROUP, EDIT_STUDENT_GROUP, READ_STUDENT_GROUP,
            GENERATE_TIMETABLE, LOCK_TIMETABLE, READ_TIMETABLE),

    /**
     * The role assigned to the teachers of the scheduled courses.
     */
    TEACHER(READ_CALENDAR_WEEK,
            EDIT_TEACHER, READ_TEACHER,
            EDIT_COURSE, READ_COURSE,
            READ_ROOM,
            READ_STUDENT_GROUP,
            READ_TIMETABLE),

    /**
     * The role assigned to the simple visitors of the application (typically, students).
     */
    VISITOR(READ_TIMETABLE);

    /**
     * The set of permissions a user with this role is granted.
     */
    private final Set<Permission> permissions;

    /**
     * Creates a new Role.
     *
     * @param first The first permission of the Role.
     * @param rest The other permissions of the Role.
     */
    Role(Permission first, Permission... rest) {
        this.permissions = EnumSet.of(first, rest);
    }

    /**
     * Gives the name of this role, as used in the application.
     *
     * @return The name of this role.
     */
    public String getRoleName() {
        return "ROLE_" + name();
    }

    /**
     * Gives the authorities granted to this role.
     * It includes the role itself and all its permissions.
     *
     * @return The authorities granted to this role.
     */
    public List<SimpleGrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(getRoleName()));
        for (Permission permission : permissions) {
            authorities.add(new SimpleGrantedAuthority(permission.getPermissionName()));
        }
        return authorities;
    }

}
