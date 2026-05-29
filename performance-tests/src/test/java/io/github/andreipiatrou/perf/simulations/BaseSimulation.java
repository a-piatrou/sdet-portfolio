package io.github.andreipiatrou.perf.simulations;

import static io.gatling.javaapi.http.HttpDsl.http;

import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import io.github.andreipiatrou.perf.config.Configuration;

public abstract class BaseSimulation extends Simulation {

    protected final HttpProtocolBuilder httpProtocol = http.baseUrl(Configuration.BASE_URL)
            .acceptHeader("application/json")
            .contentTypeHeader("application/json")
            .userAgentHeader("sdet-portfolio-gatling")
            .shareConnections();
}
