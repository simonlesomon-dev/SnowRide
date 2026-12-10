package modele.recherche;

import java.util.ArrayList;

import modele.domaine.Liaison;
import modele.domaine.Piste;
import modele.domaine.Point;

/**
 * Parcours de glisse (F8) : partir d'un point, y revenir, faire le plus de descentes possible
 * sans dépasser une durée maximale.
 * DFS borné (chapitre 4) en récursif, avec retour arrière :
 * on marque les liaisons du chemin en cours (pas les points), car on doit pouvoir repasser par un point.
 * Une liaison n'est prise qu'une fois par boucle, ce qui garantit que la recherche s'arrête.
 * Pire cas exponentiel, mais limité par la durée maximale.
 */
public class BoucleDeGlisse {

    private Point depart;
    private int dureeMaxSec;
    private Piste.Niveau niveauMax;
    private ArrayList<Liaison> cheminCourant = new ArrayList<>();   //le chemin en train d etre essaye
    private ArrayList<Liaison> meilleur = null;                     //la meilleure boucle trouvee

    /**
     * @param depart      point de départ et d'arrivée de la boucle
     * @param dureeMaxSec durée maximale en secondes
     * @param niveauMax   niveau de piste le plus difficile accepté
     * @return la meilleure boucle, ou null s'il n'en existe aucune
     */
    public static Itineraire chercher(Point depart, int dureeMaxSec, Piste.Niveau niveauMax) {
        BoucleDeGlisse recherche = new BoucleDeGlisse();
        recherche.depart = depart;
        recherche.dureeMaxSec = dureeMaxSec;
        recherche.niveauMax = niveauMax;
        recherche.explorer(depart, 0);
        if (recherche.meilleur == null) return null;
        return new Itineraire(recherche.meilleur);
    }

    /**
     * Essaie toutes les liaisons qui partent de u, puis revient en arrière.
     * @param u     point où l'on se trouve
     * @param temps durée déjà écoulée depuis le départ, en secondes
     */
    private void explorer(Point u, int temps) {
        //1. on est revenu au depart : est ce une meilleure boucle ?
        if (u == depart && !cheminCourant.isEmpty()) {
            garderSiMeilleur();
        }

        //2. on essaie chaque liaison qui part de u
        for (Liaison l : u.getSortantes()) {
            if (!Dijkstra.estAcceptee(l, niveauMax)) continue;     //fermee ou trop difficile
            if (cheminCourant.contains(l)) continue;               //deja prise dans cette boucle
            int nouveauTemps = temps + l.getDureeSec();
            if (nouveauTemps > dureeMaxSec) continue;              //la borne : trop long, on n y va pas

            cheminCourant.add(l);                                  //on avance
            explorer(l.getDestination(), nouveauTemps);
            cheminCourant.remove(cheminCourant.size() - 1);        //retour arriere : on enleve la liaison
        }
    }

    /** Plus de descentes = mieux ; à égalité, la boucle la plus courte gagne. */
    private void garderSiMeilleur() {
        Itineraire essai = new Itineraire(cheminCourant);
        if (meilleur == null) {
            meilleur = new ArrayList<>(cheminCourant);   //copie, car cheminCourant va encore changer
            return;
        }
        Itineraire actuel = new Itineraire(meilleur);
        boolean plusDeDescentes = essai.nbDescentes() > actuel.nbDescentes();
        boolean memeNombreMaisPlusCourt = essai.nbDescentes() == actuel.nbDescentes()
                && essai.dureeTotaleSec() < actuel.dureeTotaleSec();
        if (plusDeDescentes || memeNombreMaisPlusCourt) {
            meilleur = new ArrayList<>(cheminCourant);
        }
    }
}
