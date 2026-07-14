package com.sportygroup.jackpot.controller;

import com.sportygroup.jackpot.domain.Jackpot;
import com.sportygroup.jackpot.repository.JackpotRepository;
import com.sportygroup.jackpot.service.JackpotNotFoundException;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Read-only endpoints to inspect jackpot state. Not required by the assignment
 * but convenient for demoing pool growth and resets.
 */
@RestController
@RequestMapping("/api/v1/jackpots")
public class JackpotController {

    private final JackpotRepository jackpotRepository;

    public JackpotController(JackpotRepository jackpotRepository) {
        this.jackpotRepository = jackpotRepository;
    }

    @GetMapping
    public List<Jackpot> all() {
        return jackpotRepository.findAll();
    }

    @GetMapping("/{jackpotId}")
    public Jackpot byId(@PathVariable String jackpotId) {
        return jackpotRepository.findById(jackpotId)
                .orElseThrow(() -> new JackpotNotFoundException(jackpotId));
    }
}
