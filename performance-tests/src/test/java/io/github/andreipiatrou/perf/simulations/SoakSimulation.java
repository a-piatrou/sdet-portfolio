package io.github.andreipiatrou.perf.simulations;

import static io.gatling.javaapi.core.CoreDsl.constantUsersPerSec;
import static io.gatling.javaapi.core.CoreDsl.global;

import io.github.andreipiatrou.perf.config.Configuration;
import io.github.andreipiatrou.perf.scenarios.Scenarios;
import java.time.Duration;

public class SoakSimulation extends BaseSimulation {

    public SoakSimulation() {
        int durationSeconds = Math.max(Configuration.DURATION_SECONDS, 300);
        int rate = Math.max(1, Configuration.USERS / 5);

        setUp(Scenarios.readHeavyBrowse()
                        .injectOpen(constantUsersPerSec(rate).during(Duration.ofSeconds(durationSeconds))))
                .protocols(httpProtocol)
                .assertions(
                        global().responseTime().percentile3().lt(Configuration.P95_MAX_MS),
                        global().failedRequests().percent().lt(Configuration.MAX_ERROR_PERCENT));
    }
}
