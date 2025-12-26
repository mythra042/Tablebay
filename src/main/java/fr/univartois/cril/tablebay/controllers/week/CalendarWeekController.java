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

package fr.univartois.cril.tablebay.controllers.week;

import java.util.List;

import org.mapstruct.factory.Mappers;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fr.univartois.cril.tablebay.dtos.week.CalendarWeekDTO;
import fr.univartois.cril.tablebay.entities.week.CalendarWeek;
import fr.univartois.cril.tablebay.mappers.week.CalendarWeekMapper;
import fr.univartois.cril.tablebay.services.week.CalendarWeekService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

/**
 * The CalendarWeekController is a REST controller that exposes the management of calendar
 * weeks.
 *
 * @author Hugo Gibaszek
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@RestController
@RequestMapping("/api/week")
public class CalendarWeekController {

    /**
     * The service managing calendar weeks.
     */
    private final CalendarWeekService calendarWeekService;

    /**
     * The mapper for calendar weeks.
     */
    private final CalendarWeekMapper mapper = Mappers.getMapper(CalendarWeekMapper.class);

    /**
     * Creates a new CalendarWeekController.
     *
     * @param calendarWeekService The service managing calendar weeks.
     */
    public CalendarWeekController(CalendarWeekService calendarWeekService) {
        this.calendarWeekService = calendarWeekService;
    }

    /**
     * Gives the list of all calendar weeks.
     *
     * @return The list of all calendar weeks.
     */
    @GetMapping("/all")
    @Operation(description = "Gives the list of all calendar weeks managed by the application.")
    public List<CalendarWeekDTO> getAllWeeks() {
        List<CalendarWeek> weeks = calendarWeekService.findAll();
        return weeks.stream().map(mapper::toDTO).toList();
    }

    /**
     * Gives the list of all calendar weeks of a given year.
     *
     * @param year The year to get the weeks from.
     *
     * @return The list of all calendar weeks of the year.
     */
    @GetMapping("/all-in-year/{year}")
    @Operation(description = "Gives the list of all calendar weeks managed by the application for the given year.")
    public List<CalendarWeekDTO> getAllWeeksInYear(@PathVariable int year) {
        List<CalendarWeek> weeks = calendarWeekService.findAllInYear(year);
        return weeks.stream().map(mapper::toDTO).toList();
    }

    /**
     * Gives the list of all calendar weeks of a given academic year.
     *
     * @param year The academic year to get the weeks from.
     *
     * @return The list of all calendar weeks of the academic year.
     */
    @GetMapping("/all-in-academic-year/{year}")
    @Operation(description = "Gives the list of all calendar weeks managed by the application for the given academic year.")
    public List<CalendarWeekDTO> getAllWeeksInAcademicYear(@PathVariable int year) {
        List<CalendarWeek> weeks = calendarWeekService.findAllInAcademicYear(year);
        return weeks.stream().map(mapper::toDTO).toList();
    }

    /**
     * Creates a new week.
     *
     * @param week The week to create.
     *
     * @return The created week.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(description = "Creates a new calendar week in the application.")
    public CalendarWeekDTO createWeek(@Valid @RequestBody CalendarWeekDTO week) {
        CalendarWeek weekEntity = mapper.fromDTO(week);
        CalendarWeek createdWeek = calendarWeekService.create(weekEntity);
        return mapper.toDTO(createdWeek);
    }

    /**
     * Locks a week to prevent modifications.
     * A week is locked once its schedule has been finalized.
     *
     * @param id The identifier of the week to lock.
     */
    @PostMapping("/{id}/lock")
    @Operation(description = "Locks a calendar week to prevent further modifications.")
    public void lockWeek(@PathVariable long id) {
        if (!calendarWeekService.setLocked(id, true)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Unlocks a week to allow modifications.
     * A week can be unlocked to allow teachers to change their constraints before
     * finalizing the schedule again.
     *
     * @param id The identifier of the week to unlock.
     */
    @PostMapping("/{id}/unlock")
    @Operation(description = "Unlocks a calendar week to allow modifications.")
    public void unlockWeek(@PathVariable long id) {
        if (!calendarWeekService.setLocked(id, false)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Deletes a calendar week from the application.
     *
     * @param id The identifier of the week to delete.
     */
    @DeleteMapping("/{id}")
    @Operation(description = "Deletes a calendar week from the application.")
    public void deleteWeek(@PathVariable long id) {
        if (!calendarWeekService.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

}
