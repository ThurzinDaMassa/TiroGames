package com.modulo08.tiro.games.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerAbilitiesTest {
    @Test void shieldConsumesAFullChargeAndExpires() {
        PlayerAbilities abilities = new PlayerAbilities();

        assertTrue(abilities.activateShield());
        assertTrue(abilities.shieldActive());
        assertEquals(0f, abilities.shieldCharge());
        assertFalse(abilities.activateShield());

        abilities.update(PlayerAbilities.SHIELD_DURATION);

        assertFalse(abilities.shieldActive());
        assertEquals(0f, abilities.shieldRatio());
    }

    @Test void shieldChargeIsClampedAndCannotRechargeWhileActive() {
        PlayerAbilities abilities = new PlayerAbilities();
        abilities.activateShield();
        abilities.chargeShield(100f);
        assertEquals(0f, abilities.shieldCharge());

        abilities.update(PlayerAbilities.SHIELD_DURATION);
        abilities.chargeShield(150f);
        assertEquals(PlayerAbilities.MAX_SHIELD, abilities.shieldCharge());
    }

    @Test void empChargesRespectCapacityAndConsumption() {
        PlayerAbilities abilities = new PlayerAbilities();
        abilities.addEmp();
        abilities.addEmp();
        assertEquals(PlayerAbilities.MAX_EMP, abilities.empCharges());
        assertTrue(abilities.useEmp());
        assertTrue(abilities.useEmp());
        assertFalse(abilities.useEmp());
    }

    @Test void shieldDurationCanBeUpgraded() {
        PlayerAbilities abilities = new PlayerAbilities();
        abilities.upgradeShieldDuration();
        assertTrue(abilities.shieldDuration() > PlayerAbilities.SHIELD_DURATION);
        assertTrue(abilities.activateShield());
        abilities.update(PlayerAbilities.SHIELD_DURATION);
        assertTrue(abilities.shieldActive());
    }
}
