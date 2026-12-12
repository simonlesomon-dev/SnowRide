package modele.recherche;

import java.util.ArrayList;

import modele.domaine.Liaison;
import modele.domaine.Piste;
import modele.domaine.Point;


public class BoucleDeGlisse {

    private Point depart;
    private int dureeMaxSec;
    private Piste.Niveau niveauMax;
    private ArrayList<Liaison> cheminCourant = new ArrayList<>();//le chemin en train d etre essaye
    private ArrayList<Liaison> meilleur = null;//la meilleure boucle trouvee

    public static Itineraire chercher(Point depart, int dureeMaxSec, Piste.Niveau niveauMax) {
        BoucleDeGlisse recherche = new BoucleDeGlisse();
        recherche.depart = depart;
        recherche.dureeMaxSec = dureeMaxSec;
        recherche.niveauMax = niveauMax;
        recherche.explorer(depart, 0);
        if (recherche.meilleur == null) return null;
        return new Itineraire(recherche.meilleur);
    }

    private void explorer(Point u, int temps) {
        //on est revenu au depart : est ce une meilleure boucle ?
        if (u == depart && !cheminCourant.isEmpty()) {
            garderSiMeilleur();
        }

        //on essaie chaque liaison qui part de u
        for (Liaison l : u.getSortantes()) {
            if (!Dijkstra.estAcceptee(l, niveauMax)) continue;//fermee ou trop difficile
            if (cheminCourant.contains(l)) continue;//deja prise dans cette boucle
            int nouveauTemps = temps + l.getDureeSec();
            if (nouveauTemps > dureeMaxSec) continue;//la borne : trop long, on n y va pas

            cheminCourant.add(l);//on avance
            explorer(l.getDestination(), nouveauTemps);
            cheminCourant.remove(cheminCourant.size() - 1);//retour arriere : on enleve la liaison
        }
    }

    //Plus de descentes = mieux ; à égalité, la boucle la plus courte gagne.
    private void garderSiMeilleur() {
        Itineraire essai = new Itineraire(cheminCourant);
        if (meilleur == null) {
            meilleur = new ArrayList<>(cheminCourant);//copie, car cheminCourant va encore changer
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
