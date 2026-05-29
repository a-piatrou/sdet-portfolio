package io.github.andreipiatrou.perf.simulations;

import static io.gatling.javaapi.core.CoreDsl.atOnceUsers;
import static io.gatling.javaapi.core.CoreDsl.details;
import static io.gatling.javaapi.core.CoreDsl.global;

import io.github.andreipiatrou.perf.scenarios.Scenarios;

public class SmokeSimulation extends BaseSimulation {

    public SmokeSimulation() {
        setUp(Scenarios.readHeavyBrowse().injectOpen(atOnceUsers(1)))
                .protocols(httpProtocol)
                .assertions(
                        global().failedRequests().count().is(0L),
                        details("Search books").responseTime().max().lt(2000));
    }
}
