package modele.recherche;

import java.util.ArrayList;

import modele.domaine.Liaison;
import modele.domaine.Piste;

/**
 * Résultat d'une recherche : la suite des liaisons à emprunter, dans l'ordre.
 * On garde les liaisons (et pas seulement les points) car deux pistes peuvent relier les mêmes points.
 */
public class Itineraire {

    private ArrayList<Liaison> etapes;

    public Itineraire(ArrayList<Liaison> etapes) {
        this.etapes = etapes;
    }

    public ArrayList<Liaison> getEtapes() { return etapes; }

    /** @return la somme des durées des étapes, en secondes */
    public int dureeTotaleSec() {
        int total = 0;
        for (Liaison l : etapes) total += l.getDureeSec();
        return total;
    }

    /** @return le nombre de pistes de l'itinéraire */
    public int nbDescentes() {
        int nb = 0;
        for (Liaison l : etapes) {
            if (l instanceof Piste) nb++;
        }
        return nb;
    }

    /** @return le niveau de la piste la plus difficile de l'itinéraire (VERTE s'il n'y a aucune piste) */
    public Piste.Niveau niveauMax() {
        Piste.Niveau max = Piste.Niveau.VERTE;
        for (Liaison l : etapes) {
            if (l instanceof Piste) {
                Piste p = (Piste) l;
                if (p.getNiveau().ordinal() > max.ordinal()) max = p.getNiveau();
            }
        }
        return max;
    }
}
