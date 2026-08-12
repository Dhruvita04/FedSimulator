package com.example.billdesk.controller;

import com.example.billdesk.dto.SimulatorScenarioDto;
import com.example.billdesk.service.SimulatorScenarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/simulator")
public class SimulatorScenarioController {

    @Autowired
    private SimulatorScenarioService scenarioService;

    @GetMapping("/scenario")
    public SimulatorScenarioDto getScenario() {

        return scenarioService.getScenario();
    }

    @PostMapping("/scenario")
    public SimulatorScenarioDto setScenario(
            @RequestBody SimulatorScenarioDto scenario) {

        return scenarioService.setScenario(scenario);
    }

    @PostMapping("/reset")
    public SimulatorScenarioDto reset() {

        scenarioService.reset();

        return scenarioService.getScenario();
    }
}