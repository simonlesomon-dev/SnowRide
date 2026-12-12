package modele.gestion;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import modele.domaine.DomaineSkiable;
import modele.domaine.Equipement.Etat;
import modele.domaine.Liaison;
import modele.domaine.Remontee;


public class GestionDomaine {

    private static final String MOT_DE_PASSE = "PSG";

    private DomaineSkiable domaine;
    private ArrayList<String> journal = new ArrayList<>();

    public GestionDomaine(DomaineSkiable domaine) {
        this.domaine = domaine;
    }

    public boolean authentifier(String motDePasse) {
        return MOT_DE_PASSE.equals(motDePasse);
    }

    public boolean changerEtat(Liaison l, Etat nouvelEtat, String motif) {
        if (l.getEtat() == nouvelEtat) return false;
        noter(l.getNom() + " : " + l.getEtat() + " -> " + nouvelEtat + " (" + motif + ")");
        l.changerEtat(nouvelEtat);
        return true;
    }

    public void changerCapacite(Remontee r, int capacite) {
        if (capacite <= 0) throw new IllegalArgumentException("la capacité doit être > 0");
        noter(r.getNom() + " : capacité " + r.getCapaciteSkieursH() + " -> " + capacite + " skieurs/h");
        r.setCapaciteSkieursH(capacite);
    }

    private void noter(String texte) {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
        journal.add(date + "  " + texte);
    }

    public DomaineSkiable getDomaine() { 
        return domaine; 
        }
    public ArrayList<String> getJournal() { 
        return journal; 
        }
}
