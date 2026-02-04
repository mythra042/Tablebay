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

package fr.univartois.cril.tablebay.controllers.week;

import java.time.LocalDate;
import java.util.List;

import org.hibernate.validator.constraints.Range;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import fr.univartois.cril.tablebay.dtos.week.CalendarWeekDTO;
import fr.univartois.cril.tablebay.entities.week.CalendarWeek;
import fr.univartois.cril.tablebay.entities.week.WeekAvailability;
import fr.univartois.cril.tablebay.mappers.week.CalendarWeekMapper;
import fr.univartois.cril.tablebay.services.week.CalendarWeekService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Min;

/**
 * The CalendarWeekController is a REST controller that exposes the management of calendar
 * weeks.
 *
 * @author Hugo Gibaszek
 * @author Romain Wallon
 *
 * @version 0.1.0
 */
@Validated
@RestController
@RequestMapping("/api/week")
@Tag(name = "Weeks", description = "Manages the weeks in which courses are scheduled.")
public class CalendarWeekController {

    /**
     * The service managing calendar weeks.
     */
    private final CalendarWeekService calendarWeekService;

    /**
     * The mapper for calendar weeks.
     */
    private final CalendarWeekMapper mapper;

    /**
     * The number of time slots per day.
     * It is configured for the whole application.
     */
    @Value("${app.schedule.nbSlots}")
    private int nbSlots;

    /**
     * Creates a new CalendarWeekController.
     *
     * @param calendarWeekService The service managing calendar weeks.
     * @param mapper The mapper for calendar weeks.
     */
    public CalendarWeekController(CalendarWeekService calendarWeekService,
            CalendarWeekMapper mapper) {
        this.calendarWeekService = calendarWeekService;
        this.mapper = mapper;
    }

    /**
     * Creates a new week.
     *
     * @param startDate The starting date of the week to create.
     *
     * @return The created week.
     */
    @PostMapping("/starting-on/{startDate}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(description = "Creates a new calendar week in the application, based on its starting date.")
    @ApiResponse(responseCode = "201", description = "The week has been successfully created.")
    @ApiResponse(responseCode = "400", description = "The start date is ill formed.")
    @ApiResponse(responseCode = "409", description = "The week already exists.")
    public CalendarWeekDTO createWeek(
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Parameter(description = "The date on which the week starts.", example = "2026-01-05", required = true)
            LocalDate startDate) {
        var week = CalendarWeek.startingAt(startDate);
        week.setBaseAvailability(WeekAvailability.newRegularWeek(nbSlots));
        var createdWeek = calendarWeekService.createWeek(week);

        if (createdWeek.isPresent()) {
            // The week has indeed been created.
            return mapper.toDTO(createdWeek.get());
        }

        // The week already exists.
        throw new ResponseStatusException(HttpStatus.CONFLICT);
    }

    /**
     * Creates a new week.
     *
     * @param year The year of the week to create.
     * @param weekIndex The index of the week to create in the year.
     *
     * @return The created week.
     */
    @PostMapping("/year/{year}/week/{weekIndex}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(description = "Creates a new calendar week in the application.")
    @ApiResponse(responseCode = "201", description = "The week has been successfully created.")
    @ApiResponse(responseCode = "400", description = "The start date is ill formed.")
    @ApiResponse(responseCode = "409", description = "The week already exists.")
    public CalendarWeekDTO createWeek(
            @PathVariable
            @Min(2000)
            @Parameter(description = "The year of the week to create.", example = "2026", required = true)
            int year,

            @PathVariable
            @Range(min = 1, max = 53)
            @Parameter(description = "The week index of the week to create.", example = "2", required = true)
            int weekIndex) {
        var week = CalendarWeek.fromNumber(weekIndex, year);
        week.setBaseAvailability(WeekAvailability.newRegularWeek(nbSlots));
        var createdWeek = calendarWeekService.createWeek(week);

        if (createdWeek.isPresent()) {
            // The week has indeed been created.
            return mapper.toDTO(createdWeek.get());
        }

        // The week already exists.
        throw new ResponseStatusException(HttpStatus.CONFLICT);
    }

    /**
     * Locks a week to prevent modifications.
     * A week is locked once its schedule has been finalized.
     *
     * @param id The identifier of the week to lock.
     */
    @PatchMapping("/{id}/lock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(description = "Locks a calendar week to prevent further modifications.")
    @ApiResponse(responseCode = "204", description = "The week has been successfully locked.")
    @ApiResponse(responseCode = "404", description = "The week does not exist.")
    public void lockWeek(
            @PathVariable
            @Parameter(description = "The identifier of the week to lock.", example = "2", required = true)
            long id) {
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
    @PatchMapping("/{id}/unlock")
    @Operation(description = "Unlocks a calendar week to allow modifications.")
    @ApiResponse(responseCode = "204", description = "The week has been successfully unlocked.")
    @ApiResponse(responseCode = "404", description = "The week does not exist.")
    public void unlockWeek(
            @PathVariable
            @Parameter(description = "The identifier of the week to unlock.", example = "2", required = true)
            long id) {
        if (!calendarWeekService.setLocked(id, false)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Gives the list of all calendar weeks.
     *
     * @return The list of all calendar weeks.
     */
    @GetMapping("/all")
    @Operation(description = "Gives the list of all calendar weeks managed by the application.")
    @ApiResponse(responseCode = "200", description = "This request always succeeds.")
    public List<CalendarWeekDTO> getAllWeeks() {
        var weeks = calendarWeekService.findAll();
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
    @ApiResponse(responseCode = "200", description = "The weeks have been retrieved.")
    @ApiResponse(responseCode = "400", description = "The year is ill formed.")
    public List<CalendarWeekDTO> getAllWeeksInYear(
            @PathVariable
            @Min(2026)
            @Parameter(description = "The year of the weeks to get.", example = "2026", required = true)
            int year) {
        var weeks = calendarWeekService.findAllInYear(year);
        return weeks.stream().map(mapper::toDTO).toList();
    }

    /**
     * Gives the list of all calendar weeks of a given academic year.
     *
     * @param startYear The starting year of the academic year to get the weeks from.
     *
     * @return The list of all calendar weeks of the academic year.
     */
    @GetMapping("/all-in-academic-year/{startYear}")
    @Operation(description = "Gives the list of all calendar weeks managed by the application for the given academic year.")
    @ApiResponse(responseCode = "200", description = "The weeks have been retrieved.")
    @ApiResponse(responseCode = "400", description = "The year is ill formed.")
    public List<CalendarWeekDTO> getAllWeeksInAcademicYear(
            @PathVariable
            @Min(2026)
            @Parameter(description = "The year of the weeks to get.", example = "2026", required = true)
            int startYear) {
        var weeks = calendarWeekService.findAllInAcademicYear(startYear);
        return weeks.stream().map(mapper::toDTO).toList();
    }

    /**
     * Deletes a calendar week from the application.
     *
     * @param id The identifier of the week to delete.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(description = "Deletes a calendar week from the application.")
    @ApiResponse(responseCode = "204", description = "The week has been successfully deleted.")
    @ApiResponse(responseCode = "404", description = "The week does not exist.")
    public void deleteWeek(
            @PathVariable
            @Parameter(description = "The identifier of the week to delete.", example = "2", required = true)
            long id) {
        if (!calendarWeekService.delete(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

}
