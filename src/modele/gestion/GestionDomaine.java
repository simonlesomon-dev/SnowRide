package modele.gestion;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import modele.domaine.DomaineSkiable;
import modele.domaine.Equipement.Etat;
import modele.domaine.Liaison;
import modele.domaine.Remontee;

/**
 * Actions du gestionnaire sur le domaine (UC2) : ouvrir, fermer, changer une capacité.
 * Chaque changement est noté dans un journal.
 */
public class GestionDomaine {

    private static final String MOT_DE_PASSE = "snowride";   //hypothese : un seul mot de passe gestionnaire

    private DomaineSkiable domaine;
    private ArrayList<String> journal = new ArrayList<>();

    public GestionDomaine(DomaineSkiable domaine) {
        this.domaine = domaine;
    }

    /** @return true si le mot de passe est le bon */
    public boolean authentifier(String motDePasse) {
        return MOT_DE_PASSE.equals(motDePasse);
    }

    /**
     * Ouvre ou ferme une liaison et le note dans le journal.
     * @return false si la liaison était déjà dans cet état (rien n'est noté)
     */
    public boolean changerEtat(Liaison l, Etat nouvelEtat, String motif) {
        if (l.getEtat() == nouvelEtat) return false;
        noter(l.getNom() + " : " + l.getEtat() + " -> " + nouvelEtat + " (" + motif + ")");
        l.changerEtat(nouvelEtat);
        return true;
    }

    /**
     * Change la capacité d'une remontée (stratégies : augmenter, remplacer ; doubler = capacité x 2).
     * @throws IllegalArgumentException si la capacité n'est pas positive
     */
    public void changerCapacite(Remontee r, int capacite) {
        if (capacite <= 0) throw new IllegalArgumentException("la capacité doit être > 0");
        noter(r.getNom() + " : capacité " + r.getCapaciteSkieursH() + " -> " + capacite + " skieurs/h");
        r.setCapaciteSkieursH(capacite);
    }

    private void noter(String texte) {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"));
        journal.add(date + "  " + texte);
    }

    public DomaineSkiable getDomaine() { return domaine; }
    public ArrayList<String> getJournal() { return journal; }
}
