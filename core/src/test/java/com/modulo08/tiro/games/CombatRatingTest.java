package com.modulo08.tiro.games;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CombatRatingTest {
    @Test void chainRaisesTheMultiplierAtPredictableThresholds() {
        CombatRating rating = new CombatRating();

        assertEquals(100, rating.registerKill(100));
        assertEquals(100, rating.registerKill(100));
        assertEquals(200, rating.registerKill(100));
        assertEquals(3, rating.chain());
        assertEquals(2, rating.multiplier());
        assertEquals(3, rating.bestChain());
    }

    @Test void expiredChainResetsCurrentValueButPreservesBest() {
        CombatRating rating = new CombatRating();
        rating.registerKill(100);
        rating.registerKill(100);

        rating.update(CombatRating.CHAIN_DURATION + .01f);

        assertEquals(0, rating.chain());
        assertEquals(1, rating.multiplier());
        assertEquals(2, rating.bestChain());
    }

    @Test void grazeRewardsRiskAndExtendsAnActiveChain() {
        CombatRating rating = new CombatRating();
        rating.registerKill(100);
        rating.update(1f);
        float before = rating.remainingRatio();

        assertEquals(25, rating.registerGraze());
        assertTrue(rating.remainingRatio() > before);
    }

    @Test void negativeValuesCannotCreateNegativeScore() {
        assertEquals(0, new CombatRating().registerKill(-100));
    }
}
