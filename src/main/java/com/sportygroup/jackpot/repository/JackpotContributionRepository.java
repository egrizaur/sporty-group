package com.sportygroup.jackpot.repository;

import com.sportygroup.jackpot.domain.JackpotContribution;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JackpotContributionRepository extends JpaRepository<JackpotContribution, Long> {

    Optional<JackpotContribution> findFirstByBetIdOrderByCreatedAtDesc(String betId);
}
