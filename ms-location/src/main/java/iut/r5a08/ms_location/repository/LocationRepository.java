package iut.r5a08.ms_location.repository;

import iut.r5a08.ms_location.model.Location;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LocationRepository extends JpaRepository<Location, Long> {

    List<Location> findByUserId(Long userId);
}