package com.virginholidays.backend.test.resource;

import com.virginholidays.backend.test.api.Flight;
import com.virginholidays.backend.test.service.FlightInfoService;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static java.util.concurrent.CompletableFuture.completedFuture;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

/**
 * The FlightInfoResource unit tests
 *
 * @author Geoff Perks
 */
@ExtendWith(MockitoExtension.class)
class FlightInfoResourceTest {

    @Mock
    private FlightInfoService flightInfoService;

    @InjectMocks
    private FlightInfoResource resource;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(resource).build();
    }

    @Test
    void returnsFlightsForTheRequestedDate() throws Exception {
        Flight antigua = new Flight(LocalTime.of(9, 0), "Antigua", "ANU", "VS033", List.of(DayOfWeek.TUESDAY));
        when(flightInfoService.findFlightByDate(any())).thenReturn(completedFuture(Optional.of(List.of(antigua))));

        MvcResult result = mockMvc.perform(get("/2026-12-08/results"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-cache"))
                .andExpect(jsonPath("$[0].departureTime").value("09:00"))
                .andExpect(jsonPath("$[0].destination").value("Antigua"))
                .andExpect(jsonPath("$[0].iata").value("ANU"))
                .andExpect(jsonPath("$[0].flightNo").value("VS033"))
                .andExpect(jsonPath("$[0].days[0]").value("TUESDAY"));

        verify(flightInfoService).findFlightByDate(LocalDate.of(2026, 12, 8));
    }

    @Test
    void returnsNoContentWhenThereAreNoFlights() throws Exception {
        when(flightInfoService.findFlightByDate(any())).thenReturn(completedFuture(Optional.empty()));

        MvcResult result = mockMvc.perform(get("/2026-12-09/results"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(result))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void rejectsAnInvalidDate() throws Exception {
        mockMvc.perform(get("/not-a-date/results"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/2026-02-30/results"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(flightInfoService);
    }
}
