package com.virginholidays.backend.test.resource;

import com.virginholidays.backend.test.api.Flight;
import com.virginholidays.backend.test.service.FlightInfoService;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletionStage;
import static org.springframework.http.CacheControl.noCache;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import static org.springframework.http.ResponseEntity.status;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author Geoff Perks
 *
 * The FlightInfoResource
 */
@RestController
public class FlightInfoResource {

    private final FlightInfoService flightInfoService;

    /**
     * The constructor
     *
     * @param flightInfoService the flightInfoService
     */
    public FlightInfoResource(FlightInfoService flightInfoService) {
        this.flightInfoService = flightInfoService;
    }

    /**
     * Resource method for returning flight results
     *
     * @param date the chosen date
     * @return flights for the day of the chosen date
     */

    // I could have kept the date as a String with @NotEmpty, but that only works if the controller is
    // annotated with @Validated. Even then I'd still have to parse the String myself, return a 400 when
    // parsing fails, and add a global exception handler so a ConstraintViolationException doesn't come
    // back as a 500. @DateTimeFormat does all of that for me: Spring converts the path variable straight
    // into a LocalDate, and anything that isn't a valid yyyy-MM-dd date is rejected with a 400 before
    // this method is even called. Moreover, @NotEmpty is for strings and collections. On a LocalDate
    // it would throw an error at runtime.

    @RequestMapping(method = RequestMethod.GET, path = "/{date}/results")
    public CompletionStage<ResponseEntity<?>> getResults(@PathVariable("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        return flightInfoService.findFlightByDate(date).thenApply(maybeResults -> {

            // no results, no content
            if (maybeResults.isEmpty()) {
                return status(HttpStatus.NO_CONTENT).cacheControl(noCache()).build();
            }

            List<Flight> results = maybeResults.get();

            return status(HttpStatus.OK).cacheControl(noCache()).body(results);
        });
    }
}
