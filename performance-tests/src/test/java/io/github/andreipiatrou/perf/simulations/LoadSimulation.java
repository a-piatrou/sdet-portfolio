package io.github.andreipiatrou.perf.simulations;

import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.CoreDsl.nothingFor;
import static io.gatling.javaapi.core.CoreDsl.rampUsers;

import io.github.andreipiatrou.perf.config.Configuration;
import io.github.andreipiatrou.perf.scenarios.Scenarios;
import java.time.Duration;

public class LoadSimulation extends BaseSimulation {

    public LoadSimulation() {
        setUp(Scenarios.readHeavyBrowse()
                        .injectOpen(
                                nothingFor(Duration.ofSeconds(2)),
                                rampUsers(Configuration.USERS).during(Duration.ofSeconds(Configuration.RAMP_SECONDS))))
                .protocols(httpProtocol)
                .maxDuration(Duration.ofSeconds(Configuration.DURATION_SECONDS + Configuration.RAMP_SECONDS + 10))
                .assertions(
                        global().responseTime().percentile3().lt(Configuration.P95_MAX_MS),
                        global().failedRequests().percent().lt(Configuration.MAX_ERROR_PERCENT));
    }
}
