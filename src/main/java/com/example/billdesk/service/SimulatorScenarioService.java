package com.example.billdesk.service;

import com.example.billdesk.dto.SimulatorScenarioDto;
import org.springframework.stereotype.Service;

@Service
public class SimulatorScenarioService {

    private volatile SimulatorScenarioDto scenario =
            createDefaultScenario();

    private static SimulatorScenarioDto createDefaultScenario() {

        SimulatorScenarioDto s =
                new SimulatorScenarioDto();

        s.setOutcome("SUCCESS");
        s.setDelayMs(0);
        s.setDropResponse(false);
        s.setDuplicateResponse(false);
        s.setInvalidHmac(false);
        s.setInvalidEncryption(false);

        return s;
    }

    public SimulatorScenarioDto getScenario() {
        return scenario;
    }

    public synchronized SimulatorScenarioDto setScenario(
            SimulatorScenarioDto newScenario) {

        if (newScenario == null) {
            throw new IllegalArgumentException(
                    "Scenario cannot be null"
            );
        }

        String outcome = newScenario.getOutcome();

        if (outcome == null || outcome.isBlank()) {
            outcome = "SUCCESS";
        }

        outcome = outcome.trim().toUpperCase();

        if (!outcome.equals("SUCCESS")
                && !outcome.equals("FAILURE")
                && !outcome.equals("PENDING")) {

            throw new IllegalArgumentException(
                    "Outcome must be SUCCESS, FAILURE or PENDING"
            );
        }

        newScenario.setOutcome(outcome);

        if (newScenario.getDelayMs() == null
                || newScenario.getDelayMs() < 0) {

            newScenario.setDelayMs(0);
        }

        scenario = newScenario;

        return scenario;
    }

    public synchronized void reset() {
        scenario = createDefaultScenario();
    }
}