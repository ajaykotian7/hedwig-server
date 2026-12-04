package dev.ajaykotian.hedwig.health;


import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Health")
@RestController
@RequestMapping("/api")
class HealthController {
    record HealthResponse(String status) {
    }

    @GetMapping("/health")
    HealthResponse health() {
        return new HealthResponse("ok");
    }
}
