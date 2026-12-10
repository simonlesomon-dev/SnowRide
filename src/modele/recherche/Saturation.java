package modele.recherche;

import modele.domaine.Remontee;

/**
 * Deuxième indicateur du rendu 4 : le taux de sollicitation d'une remontée.
 * On suppose que tous les skieurs prennent l'itinéraire le plus rapide (H31) :
 * chaque remontée de cet itinéraire reçoit toute la demande.
 */
public class Saturation {

    /** @return charge / capacité, en pourcentage */
    public static int tauxPourcent(Remontee r, int skieursParHeure) {
        return (int) Math.round(skieursParHeure * 100.0 / r.getCapaciteSkieursH());   //arrondi au plus proche
    }

    /** Moins de 80 % : fluide ; de 80 à 100 % : tendu ; plus de 100 % : saturé (une file d'attente se forme). */
    public static String statut(int taux) {
        if (taux < 80) return "fluide";
        if (taux <= 100) return "tendu";
        return "sature";
    }
}
