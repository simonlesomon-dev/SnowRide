package modele.recherche;

import java.util.ArrayList;

import modele.domaine.DomaineSkiable;
import modele.domaine.Piste;
import modele.domaine.Point;

/**
 * Extension F9 : compromis entre la durée et la difficulté.
 * On lance Dijkstra 4 fois, en acceptant d'abord les vertes seulement, puis jusqu'au bleu,
 * jusqu'au rouge et jusqu'au noir. On garde un itinéraire seulement s'il est
 * strictement plus rapide que le précédent (sinon, plus difficile sans rien gagner).
 * Complexité : 4 fois celle de Dijkstra.
 */
public class Multicritere {

    /**
     * @return les itinéraires retenus, du plus facile au plus rapide (liste vide si aucun)
     */
    public static ArrayList<Itineraire> calculer(DomaineSkiable domaine, Point depart, Point arrivee) {
        ArrayList<Itineraire> retenus = new ArrayList<>();
        int meilleureDuree = Integer.MAX_VALUE;

        for (Piste.Niveau niveau : Piste.Niveau.values()) {   //VERTE, BLEUE, ROUGE, NOIRE dans l ordre
            Itineraire it = Dijkstra.calculer(domaine, depart, arrivee, niveau);
            if (it != null && it.dureeTotaleSec() < meilleureDuree) {
                retenus.add(it);
                meilleureDuree = it.dureeTotaleSec();
            }
        }
        return retenus;
    }
}
