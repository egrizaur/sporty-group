package com.sportygroup.jackpot.controller;

import com.sportygroup.jackpot.dto.PublishBetRequest;
import com.sportygroup.jackpot.dto.PublishBetResponse;
import com.sportygroup.jackpot.dto.RewardResponse;
import com.sportygroup.jackpot.messaging.BetEventPublisher;
import com.sportygroup.jackpot.service.JackpotService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/bets")
public class BetController {

    private final BetEventPublisher betEventPublisher;
    private final JackpotService jackpotService;

    public BetController(BetEventPublisher betEventPublisher, JackpotService jackpotService) {
        this.betEventPublisher = betEventPublisher;
        this.jackpotService = jackpotService;
    }

    /**
     * Use case 1: publish a bet to the {@code jackpot-bets} topic.
     */
    @PostMapping
    public ResponseEntity<PublishBetResponse> publishBet(@Valid @RequestBody PublishBetRequest request) {
        betEventPublisher.publish(request.toMessage());
        return ResponseEntity.accepted()
                .body(new PublishBetResponse(request.betId(), "PUBLISHED"));
    }

    /**
     * Use case 4: evaluate whether a contributing bet wins the jackpot reward.
     */
    @PostMapping("/{betId}/reward")
    public ResponseEntity<RewardResponse> evaluateReward(@PathVariable String betId) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(jackpotService.evaluateReward(betId));
    }
}
