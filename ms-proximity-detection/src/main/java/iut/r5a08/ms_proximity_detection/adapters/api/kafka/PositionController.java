package iut.r5a08.ms_proximity_detection.adapters.api.kafka;

import iut.r5a08.ms_proximity_detection.domain.port.api.DetectProximityUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/proximity/positions")
public class PositionController {

    private static final Logger log = LoggerFactory.getLogger(PositionController.class);

    private final DetectProximityUseCase detectProximity;

    public PositionController(DetectProximityUseCase detectProximity) {
        this.detectProximity = detectProximity;
    }

    @PostMapping
    public void onPositionUpdated(@RequestBody LocationUpdatedMessage message) {
        log.debug("Position reçue : {}", message);
        detectProximity.onPositionUpdated(message.toPosition());
    }
}
