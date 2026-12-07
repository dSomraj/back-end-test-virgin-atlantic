package com.virginholidays.backend.test.repository;

import com.virginholidays.backend.test.api.Flight;
import com.virginholidays.backend.test.configuration.DataSourceConfiguration;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.time.DayOfWeek;
import static java.time.LocalTime.parse;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static java.util.concurrent.CompletableFuture.completedFuture;
import java.util.concurrent.CompletionStage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Repository;

/**
 * The implementation of FlightInfoRepository
 *
 * @author Geoff Perks
 */
@Repository
public class FlightInfoRepositoryImpl implements FlightInfoRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(FlightInfoRepositoryImpl.class);

    private final ResourceLoader resourceLoader;

    private final DataSourceConfiguration dataSourceConfiguration;

    private volatile List<Flight> flights;

    /**
     * The constructor
     * @param resourceLoader          the resource loader
     * @param dataSourceConfiguration the datasource config
     */
    public FlightInfoRepositoryImpl(ResourceLoader resourceLoader, DataSourceConfiguration dataSourceConfiguration) {
        this.resourceLoader = resourceLoader;
        this.dataSourceConfiguration = dataSourceConfiguration;
    }

    @Override
    public CompletionStage<Optional<List<Flight>>> findAll() {
        return completedFuture(Optional.of(flights()));
    }

    /**
     * Returns the flights, reading the CSV the first time only.
     * @return the flights
     */
    private List<Flight> flights() {
        List<Flight> loaded = flights;
        if (loaded == null) {
            synchronized (this) {
                if (flights == null) {
                    flights = readCsv();
                }
                loaded = flights;
            }
        }
        return loaded;
    }

    /**
     * Reads the flights from the configured CSV location. The location can be anything the
     * ResourceLoader understands, e.g. classpath:flights.csv or file:/path/to/flights.csv
     * @return the flights
     */
    private List<Flight> readCsv() {

        String location = dataSourceConfiguration.getCsvLocation();
        LOGGER.info("Loading flight information from {}", location);

        Resource resource = resourceLoader.getResource(location);
        if (!resource.exists()) {
            throw new IllegalStateException("Flight data not found at " + location);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            return reader
                    .lines()
                    .skip(1L)
                    .map(this::flight)
                    .toList();

        } catch (IOException e) {
            LOGGER.error("Could not retrieve flight data", e);
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Maps the line from the CSV to a flight record
     * @param line the line
     * @return a flight record
     */
    private Flight flight(String line) {

        // create the tokenizer from the line in the CSV
        String[] split = line.split(",");

        // create the lists to hold the elements
        List<String> elements = new ArrayList<>();
        List<DayOfWeek> days = new ArrayList<>();

        // iterate the tokens and add the elements to the list
        int index = 0;

        for (String token : split) {

            if (token != null && !token.isBlank()) {
                switch (index) {
                    case 4 -> days.add(DayOfWeek.SUNDAY);
                    case 5 -> days.add(DayOfWeek.MONDAY);
                    case 6 -> days.add(DayOfWeek.TUESDAY);
                    case 7 -> days.add(DayOfWeek.WEDNESDAY);
                    case 8 -> days.add(DayOfWeek.THURSDAY);
                    case 9 -> days.add(DayOfWeek.FRIDAY);
                    case 10 -> days.add(DayOfWeek.SATURDAY);
                    default -> elements.add(token);
                }
            }
            index++;
        }

        // Build the properties of the flight
        return new Flight(parse(elements.get(0)), elements.get(1), elements.get(2), elements.get(3), days);
    }
}
