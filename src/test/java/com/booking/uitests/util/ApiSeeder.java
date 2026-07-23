package com.booking.uitests.util;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Seeds bookings directly against booking-api's REST endpoint setting up state
 */
public final class ApiSeeder {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    private ApiSeeder() {
    }

    // 09:00-17:00, 60-minute slots, see booking-api's application.yml)
    // use last slot of last day of week (Sun)
    public static LocalDateTime[] lastSlotOfThisWeekSunday() {
        LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);
        
        // Sun 4pm
        LocalDateTime start = LocalDateTime.of(sunday, LocalTime.of(16, 0));
        return new LocalDateTime[]{start, start.plusHours(1)};
    }

    public static void fillSlotToCapacity(String apiBaseUrl, LocalDateTime start, LocalDateTime end, int capacity) {
        for (int i = 1; i <= capacity; i++) {
            createBooking(apiBaseUrl, start, end, "Seed Guest " + i);
        }
    }

    private static void createBooking(String apiBaseUrl, LocalDateTime start, LocalDateTime end, String name) {
        String json = "{\"timeslotStart\":\"" + start.format(ISO) + "\","
                + "\"timeslotEnd\":\"" + end.format(ISO) + "\","
                + "\"name\":\"" + name + "\"}";

        HttpRequest request = HttpRequest.newBuilder(URI.create(apiBaseUrl + "/api/bookings"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        try {
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 201 || response.statusCode() == 409) {
                // 409 means the slot is already at capacity from a previous run against this
                // persistent backend - that's the state fillSlotToCapacity wants anyway, since
                // this always targets the same fixed slot, so treat it as a no-op, not a failure.
                return;
            }
            throw new IllegalStateException("Seed booking failed with status " + response.statusCode() + ": " + response.body());
        } catch (IOException | InterruptedException e) {
            throw new IllegalStateException("Failed to seed booking against " + apiBaseUrl, e);
        }
    }
}
