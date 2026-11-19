package iut.r5a08.ms_location.service;

import iut.r5a08.ms_location.client.UserGrpcClient;
import iut.r5a08.ms_location.dto.LocationRequestDTO;
import iut.r5a08.ms_location.dto.LocationResponseDTO;
import iut.r5a08.ms_location.exception.LocationNotFoundException;
import iut.r5a08.ms_location.exception.UserNotFoundException;
import iut.r5a08.ms_location.kafka.LocationEventPublisher;
import iut.r5a08.ms_location.mapper.LocationMapper;
import iut.r5a08.ms_location.model.Location;
import iut.r5a08.ms_location.repository.LocationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocationService {

    private final LocationRepository locationRepository;
    private final LocationMapper locationMapper;
    private final UserGrpcClient userClient;
    private final LocationEventPublisher eventPublisher;

    public LocationService(LocationRepository locationRepository,
                           LocationMapper locationMapper,
                           UserGrpcClient userClient,
                           LocationEventPublisher eventPublisher) {
        this.locationRepository = locationRepository;
        this.locationMapper = locationMapper;
        this.userClient = userClient;
        this.eventPublisher = eventPublisher;
    }

    public LocationResponseDTO createLocation(LocationRequestDTO request) {
        if (request.userId() == null || !userClient.userExists(request.userId())) {
            throw new UserNotFoundException(request.userId());
        }
        Location locationToSave = locationMapper.map(request);
        Location savedLocation = locationRepository.save(locationToSave);
        eventPublisher.publish(savedLocation);
        return locationMapper.map(savedLocation);
    }

    public LocationResponseDTO getLocation(Long id) {
        return locationRepository.findById(id)
                .map(locationMapper::map)
                .orElseThrow(() -> new LocationNotFoundException(id));
    }

    public List<LocationResponseDTO> getLocationsByUserId(Long userId) {
        return locationRepository.findByUserId(userId)
                .stream()
                .map(locationMapper::map)
                .toList();
    }
}