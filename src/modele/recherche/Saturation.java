package modele.recherche;

import modele.domaine.Remontee;

public class Saturation {

    public static int tauxPourcent(Remontee r, int skieursParHeure) {
        return (int) Math.round(skieursParHeure * 100.0 / r.getCapaciteSkieursH());   //arrondi au plus proche
    }

    public static String statut(int taux) {
        if (taux < 80) return "fluide";
        if (taux <= 100) return "tendu";
        return "sature";
    }
}
