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

package fr.univartois.cril.tablebay.services.week;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.univartois.cril.tablebay.entities.week.CalendarWeek;
import fr.univartois.cril.tablebay.repositories.week.CalendarWeekRepository;

/**
 * The CalendarWeekService is the service for dealing with {@link CalendarWeek} entities.
 *
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Service
public class CalendarWeekService {

    /**
     * The calendar week repository used to retrieve week information from the database.
     */
    private final CalendarWeekRepository calendarWeekRepository;

    /**
     * Creates a new CalendarWeekService.
     *
     * @param calendarWeekRepository The calendar week repository used to retrieve week
     *        information from the database.
     */
    public CalendarWeekService(CalendarWeekRepository calendarWeekRepository) {
        this.calendarWeekRepository = calendarWeekRepository;
    }

    /**
     * Creates a new calendar week in the database, if it does not exist yet.
     * The week is considered to already exist if a week with the same starting date is in
     * the database.
     *
     * @param week The calendar week to create.
     *
     * @return The created calendar week, or {@link Optional#empty()} if the week already
     *         exists.
     */
    @Transactional
    public Optional<CalendarWeek> createWeek(CalendarWeek week) {
        if (calendarWeekRepository.findByStartDate(week.getStartDate()).isPresent()) {
            return Optional.empty();
        }
        return Optional.of(calendarWeekRepository.save(week));
    }

    /**
     * Sets the locked status of a calendar week.
     *
     * @param id The id of the calendar week to update.
     * @param locked The new locked status.
     *
     * @return Whether the update was successful.
     */
    public boolean setLocked(long id, boolean locked) {
        var optionalWeek = calendarWeekRepository.findById(id);
        if (optionalWeek.isPresent()) {
            var week = optionalWeek.get();
            week.setLocked(locked);
            return true;
        }
        return false;
    }

    /**
     * Retrieves all calendar weeks from the database.
     *
     * @return The list of all calendar weeks.
     */
    public List<CalendarWeek> findAll() {
        return calendarWeekRepository.findAll();
    }

    /**
     * Retrieves all calendar weeks starting from the given date from the database.
     *
     * @param startDate The start date from which to retrieve calendar weeks.
     *
     * @return The list of all calendar weeks starting from the given date.
     */
    public List<CalendarWeek> findAllFrom(LocalDate startDate) {
        return calendarWeekRepository.findByStartDateAfter(startDate);
    }

    /**
     * Retrieves all calendar weeks in the given academic year from the database.
     * An academic year starts on September 1st and ends on August 31st of the following
     * year.
     *
     * @param startYear The starting year of the academic year in which to retrieve
     *        calendar weeks.
     *
     * @return The list of all calendar weeks in the given academic year.
     */
    public List<CalendarWeek> findAllInAcademicYear(int startYear) {
        return calendarWeekRepository.findByStartDateBetween(
                LocalDate.of(startYear, 9, 1),
                LocalDate.of(startYear + 1, 8, 31));
    }

    /**
     * Retrieves all calendar weeks in the given year from the database.
     *
     * @param year The year in which to retrieve calendar weeks.
     *
     * @return The list of all calendar weeks in the given year.
     */
    public List<CalendarWeek> findAllInYear(int year) {
        return calendarWeekRepository.findByStartDateBetween(
                LocalDate.of(year, 1, 1),
                LocalDate.of(year, 12, 31));
    }

    /**
     * Retrieves a calendar week by its identifier.
     *
     * @param id The identifier of the calendar week to retrieve.
     *
     * @return The calendar week with the given identifier, if it exists.
     */
    public Optional<CalendarWeek> findById(long id) {
        return calendarWeekRepository.findById(id);
    }

    /**
     * Deletes a calendar week from the database.
     *
     * @param id The id of the calendar week to delete.
     *
     * @return Whether the deletion was successful.
     */
    @Transactional
    public boolean delete(long id) {
        if (calendarWeekRepository.existsById(id)) {
            calendarWeekRepository.deleteById(id);
            return true;
        }
        return false;
    }

}
