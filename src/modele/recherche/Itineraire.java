package modele.recherche;

import java.util.ArrayList;

import modele.domaine.Liaison;
import modele.domaine.Piste;

public class Itineraire {

    private ArrayList<Liaison> etapes;

    public Itineraire(ArrayList<Liaison> etapes) {
        this.etapes = etapes;
    }

    public ArrayList<Liaison> getEtapes() { return etapes; }

    public int dureeTotaleSec() {
        int total = 0;
        for (Liaison l : etapes) total += l.getDureeSec();
        return total;
    }

    public int nbDescentes() {
        int nb = 0;
        for (Liaison l : etapes) {
            if (l instanceof Piste) nb++;
        }
        return nb;
    }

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
