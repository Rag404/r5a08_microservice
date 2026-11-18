package iut.r5a08.ms_location.mapper;

import iut.r5a08.ms_location.dto.LocationRequestDTO;
import iut.r5a08.ms_location.dto.LocationResponseDTO;
import iut.r5a08.ms_location.model.Location;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class LocationMapper {

    public Location map(LocationRequestDTO dto) {
        if (dto == null) {
            return null;
        }
        return new Location(
                dto.userId(),
                dto.latitude(),
                dto.longitude(),
                dto.timestamp() != null ? dto.timestamp() : Instant.now()
        );
    }

    public LocationResponseDTO map(Location entity) {
        if (entity == null) {
            return null;
        }
        return new LocationResponseDTO(
                entity.getId(),
                entity.getUserId(),
                entity.getLatitude(),
                entity.getLongitude(),
                entity.getTimestamp()
        );
    }
}