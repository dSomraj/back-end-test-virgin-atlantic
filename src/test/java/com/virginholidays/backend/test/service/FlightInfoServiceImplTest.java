package com.virginholidays.backend.test.service;

import com.virginholidays.backend.test.api.Flight;
import com.virginholidays.backend.test.repository.FlightInfoRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static java.time.DayOfWeek.FRIDAY;
import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.TUESDAY;
import static java.util.concurrent.CompletableFuture.completedFuture;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.when;

/**
 * The FlightInfoServiceImpl unit tests
 *
 * @author Geoff Perks
 */
@ExtendWith(MockitoExtension.class)
class FlightInfoServiceImplTest {

    private static final LocalDate TUESDAY_DATE = LocalDate.of(2026, 12, 8);

    private final Flight lasVegas = new Flight(LocalTime.of(15, 35), "Las Vegas", "LAS", "VS044", List.of(MONDAY, TUESDAY));
    private final Flight antigua = new Flight(LocalTime.of(9, 0), "Antigua", "ANU", "VS033", List.of(TUESDAY));
    private final Flight grenada = new Flight(LocalTime.of(10, 10), "Grenada", "GND", "VS089", List.of(FRIDAY));
    private final Flight cancun = new Flight(LocalTime.of(12, 20), "Cancun", "CUN", "VS093", List.of(TUESDAY));

    @Mock
    private FlightInfoRepository flightInfoRepository;

    @InjectMocks
    private FlightInfoServiceImpl service;

    @Test
    void returnsOnlyFlightsForThatDaySortedByDepartureTime() throws ExecutionException, InterruptedException {
        when(flightInfoRepository.findAll())
                .thenReturn(completedFuture(Optional.of(List.of(lasVegas, antigua, grenada, cancun))));

        Optional<List<Flight>> result = service.findFlightByDate(TUESDAY_DATE).toCompletableFuture().get();

        assertThat(result.isPresent(), equalTo(true));
        assertThat(result.get(), contains(antigua, cancun, lasVegas));
    }

    @Test
    void returnsEmptyWhenNoFlightsOperateOnThatDay() throws ExecutionException, InterruptedException {
        when(flightInfoRepository.findAll())
                .thenReturn(completedFuture(Optional.of(List.of(grenada))));

        Optional<List<Flight>> result = service.findFlightByDate(TUESDAY_DATE).toCompletableFuture().get();

        assertThat(result.isPresent(), equalTo(false));
    }

    @Test
    void returnsEmptyWhenRepositoryHasNoFlights() throws ExecutionException, InterruptedException {
        when(flightInfoRepository.findAll()).thenReturn(completedFuture(Optional.empty()));

        Optional<List<Flight>> result = service.findFlightByDate(TUESDAY_DATE).toCompletableFuture().get();

        assertThat(result.isPresent(), equalTo(false));
    }
}
