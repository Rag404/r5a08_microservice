package iut.r5a08.ms_location.controller;

import iut.r5a08.ms_location.dto.LocationRequestDTO;
import iut.r5a08.ms_location.dto.LocationResponseDTO;
import iut.r5a08.ms_location.exception.UserNotFoundException;
import iut.r5a08.ms_location.service.LocationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LocationResponseDTO createLocation(@RequestBody LocationRequestDTO request) {
        return locationService.createLocation(request);
    }

    @GetMapping("/{id}")
    public LocationResponseDTO getLocation(@PathVariable Long id) {
        return locationService.getLocation(id);
    }

    @GetMapping
    public List<LocationResponseDTO> getLocationsByUserId(@RequestParam Long userId) {
        return locationService.getLocationsByUserId(userId);
    }
}