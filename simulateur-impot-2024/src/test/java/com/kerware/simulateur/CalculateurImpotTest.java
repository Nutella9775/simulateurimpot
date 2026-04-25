package com.kerware.simulateur;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class CalculateurImpotTest {
    private CalculateurImpot calc;

    @BeforeEach
    void setUp() { 
        calc = new CalculateurImpot(); 
    }

    @Test
    void testAbattementMinimum() {
        calc.setRevenusNet(2000);
        calc.setSituationFamiliale(SituationFamiliale.CELIBATAIRE);
        calc.calculImpotSurRevenuNet();
        assertEquals(495, calc.getAbattement());
    }

    @Test
    void testAbattementMaximum() {
        calc.setRevenusNet(200000);
        calc.setSituationFamiliale(SituationFamiliale.CELIBATAIRE);
        calc.calculImpotSurRevenuNet();
        assertEquals(14171, calc.getAbattement());
    }

    @Test
    void testSituationVeufAvecEnfants() {
        calc.setRevenusNet(50000);
        calc.setSituationFamiliale(SituationFamiliale.VEUF);
        calc.setNbEnfantsACharge(1);
        calc.calculImpotSurRevenuNet();
        assertEquals(2, calc.getNbPartsFoyerFiscal());
    }

    @Test
    void testSituationPacse() {
        calc.setRevenusNet(40000);
        calc.setSituationFamiliale(SituationFamiliale.PACSE);
        calc.calculImpotSurRevenuNet();
        assertTrue(calc.getImpotSurRevenuNet() >= 0);
    }

    @Test
    void testFamilleNombreuseEtHandicap() {
        calc.setRevenusNet(80000);
        calc.setSituationFamiliale(SituationFamiliale.MARIE);
        calc.setNbEnfantsACharge(3);
        calc.setNbEnfantsSituationHandicap(1);
        calc.calculImpotSurRevenuNet();
        assertTrue(calc.getImpotSurRevenuNet() > 0);
    }

    @Test
    void testParentIsole() {
        calc.setRevenusNet(30000);
        calc.setSituationFamiliale(SituationFamiliale.DIVORCE);
        calc.setNbEnfantsACharge(1);
        calc.setParentIsole(true);
        calc.calculImpotSurRevenuNet();
        assertTrue(calc.getImpotSurRevenuNet() >= 0);
    }

    @Test
    void testDecoteCouple() {
        calc.setRevenusNet(30000);
        calc.setSituationFamiliale(SituationFamiliale.MARIE);
        calc.calculImpotSurRevenuNet();
        assertTrue(calc.getDecote() > 0);
    }

    @Test
    void testPlafonnementQuotientFamilial() {
        calc.setRevenusNet(300000);
        calc.setSituationFamiliale(SituationFamiliale.MARIE);
        calc.setNbEnfantsACharge(4);
        calc.calculImpotSurRevenuNet();
        assertTrue(calc.getImpotSurRevenuNet() > 10000);
    }
}