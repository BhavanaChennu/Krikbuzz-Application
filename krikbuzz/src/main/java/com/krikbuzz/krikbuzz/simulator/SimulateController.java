package com.krikbuzz.krikbuzz.simulator;


import com.krikbuzz.krikbuzz.match.Ball;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class SimulateController {
    private final Simulator simulator;

    public SimulateController(Simulator simulator) { this.simulator = simulator; }

    @PostMapping("/api/matches/{id}/simulate")
    public Ball simulate(@PathVariable String id) {
        if (!id.equals("demo")) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return simulator.bowl();
    }
}
