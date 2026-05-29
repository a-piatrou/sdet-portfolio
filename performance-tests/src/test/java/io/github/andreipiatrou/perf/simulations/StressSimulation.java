package io.github.andreipiatrou.perf.simulations;

import static io.gatling.javaapi.core.CoreDsl.global;
import static io.gatling.javaapi.core.CoreDsl.incrementUsersPerSec;

import io.github.andreipiatrou.perf.config.Configuration;
import io.github.andreipiatrou.perf.scenarios.Scenarios;
import java.time.Duration;

public class StressSimulation extends BaseSimulation {

    public StressSimulation() {
        int startRate = Math.max(1, Configuration.USERS / 10);
        int steps = 6;
        int stepDuration = Math.max(5, Configuration.DURATION_SECONDS / steps);

        setUp(Scenarios.readHeavyBrowse()
                        .injectOpen(incrementUsersPerSec(startRate)
                                .times(steps)
                                .eachLevelLasting(Duration.ofSeconds(stepDuration))
                                .separatedByRampsLasting(Duration.ofSeconds(5))
                                .startingFrom(startRate)))
                .protocols(httpProtocol)
                .assertions(
                        global().failedRequests().percent().lt(5.0),
                        global().responseTime().percentile3().lt(Configuration.P95_MAX_MS * 3));
    }
}
