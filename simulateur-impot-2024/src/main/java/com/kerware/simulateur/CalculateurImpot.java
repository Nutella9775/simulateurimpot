package com.kerware.simulateur;


public class CalculateurImpot implements ICalculateurImpot {

    private static final int[] LIMITES_TRANCHES = {0, 11294, 28797, 82341, 177106, Integer.MAX_VALUE};
    private static final double[] TAUX_TRANCHES = {0.0, 0.11, 0.30, 0.41, 0.45};
    private static final double PLAFOND_DEMI_PART = 1759.0;

    private int revenusNet;
    private SituationFamiliale situationFamiliale;
    private int nbEnfants;
    private int nbEnfantsHandicapes;
    private boolean parentIsole;

    private int abattement;
    private int revenuFiscalRef;
    private double nbParts;
    private int impotAvantDecote;
    private int decote;
    private int impotFinal;

    @Override public void setRevenusNet(int rn) { this.revenusNet = rn; }
    @Override public void setSituationFamiliale(SituationFamiliale sf) { this.situationFamiliale = sf; }
    @Override public void setNbEnfantsACharge(int nbe) { this.nbEnfants = nbe; }
    @Override public void setNbEnfantsSituationHandicap(int nbesh) { this.nbEnfantsHandicapes = nbesh; }
    @Override public void setParentIsole(boolean pi) { this.parentIsole = pi; }

    @Override
    public void calculImpotSurRevenuNet() {
        this.abattement = calculerAbattement(revenusNet);
        this.revenuFiscalRef = revenusNet - abattement;

        double partsDeclarant = determinerPartsDeclarant();
        this.nbParts = calculerTotalParts(partsDeclarant);

        this.impotAvantDecote = calculerImpotAvecPlafonnement(partsDeclarant);

        this.decote = calculerDecote(this.impotAvantDecote, partsDeclarant);
        this.impotFinal = Math.max(0, impotAvantDecote - decote);
    }

    private int calculerAbattement(int revenu) {
        int res = (int) Math.round(revenu * 0.10);
        if (res > 14171) return 14171;
        if (res < 495) return 495;
        return res;
    }

    private double determinerPartsDeclarant() {
        if (situationFamiliale == SituationFamiliale.MARIE || situationFamiliale == SituationFamiliale.PACSE) return 2.0;
        if (situationFamiliale == SituationFamiliale.VEUF && nbEnfants > 0) return 2.0;
        return 1.0;
    }

    private double calculerTotalParts(double partsBase) {
        double pEnfants = (nbEnfants <= 2) ? nbEnfants * 0.5 : 1.0 + (nbEnfants - 2);
        double pHandicap = nbEnfantsHandicapes * 0.5;
        double pIsole = (parentIsole && nbEnfants > 0) ? 0.5 : 0.0;
        return partsBase + pEnfants + pHandicap + pIsole;
    }

    private int simulerTranches(double revenuImposable, double parts) {
        double quotient = revenuImposable / parts;
        double cumul = 0;
        for (int i = 0; i < 5; i++) {
            if (quotient > LIMITES_TRANCHES[i]) {
                double base = Math.min(quotient, LIMITES_TRANCHES[i+1]) - LIMITES_TRANCHES[i];
                cumul += base * TAUX_TRANCHES[i];
            }
        }
        return (int) Math.round(cumul * parts);
    }

    private int calculerImpotAvecPlafonnement(double partsDeclarant) {
        int impPlein = simulerTranches(revenuFiscalRef, nbParts);
        int impBase = simulerTranches(revenuFiscalRef, partsDeclarant);
        
        double gain = impBase - impPlein;
        double plafond = ((nbParts - partsDeclarant) / 0.5) * PLAFOND_DEMI_PART;
        
        return (gain > plafond) ? (int) Math.round(impBase - plafond) : impPlein;
    }

    private int calculerDecote(int montant, double partsDeclarant) {
        double seuil = (partsDeclarant == 1.0) ? 1929 : 3191;
        double maxDecote = (partsDeclarant == 1.0) ? 873 : 1444;
        if (montant >= seuil) return 0;
        int calcul = (int) Math.round(maxDecote - (montant * 0.4525));
        return Math.min(montant, calcul);
    }

    @Override public int getRevenuFiscalReference() { return revenuFiscalRef; }
    @Override public int getAbattement() { return abattement; }
    @Override public int getNbPartsFoyerFiscal() { return (int) nbParts; }
    @Override public int getImpotAvantDecote() { return impotAvantDecote; }
    @Override public int getDecote() { return decote; }
    @Override public int getImpotSurRevenuNet() { return impotFinal; }
}