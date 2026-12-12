package modele.recherche;

import java.util.ArrayList;

import modele.domaine.DomaineSkiable;
import modele.domaine.Piste;
import modele.domaine.Point;

//complexité = 4x cetet de dikstra
public class Multicritere {

    public static ArrayList<Itineraire> calculer(DomaineSkiable domaine, Point depart, Point arrivee) {
        ArrayList<Itineraire> retenus = new ArrayList<>();
        int meilleureDuree = Integer.MAX_VALUE;

        for (Piste.Niveau niveau : Piste.Niveau.values()) {//VERTE, BLEUE, ROUGE, NOIRE dans l ordre
            Itineraire it = Dijkstra.calculer(domaine, depart, arrivee, niveau);
            if (it != null && it.dureeTotaleSec() < meilleureDuree) {
                retenus.add(it);
                meilleureDuree = it.dureeTotaleSec();
            }
        }
        return retenus;
    }
}
