package com.ragitene.flutterbackendjava.health;

import com.ragitene.flutterbackendjava.common.ApiResponse;
import java.lang.management.ManagementFactory;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    @GetMapping("/health")
    ApiResponse<Map<String, Object>> health() {
        long uptimeSeconds = ManagementFactory.getRuntimeMXBean().getUptime() / 1000;
        return ApiResponse.success("Service is healthy", Map.of(
                "service", "user-auth",
                "uptime", uptimeSeconds
        ));
    }
}
