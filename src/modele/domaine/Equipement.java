package modele.domaine;

/**
 * Tout ce qui peut être ouvert ou fermé par un gestionnaire.
 * Classe abstraite : on ne crée jamais un "équipement" tout seul,
 * seulement des pistes ou des remontées.
 */
public abstract class Equipement {

    /** Les deux états possibles. */
    public enum Etat { OUVERT, FERME }

    private Etat etat;

    /** @param etat état de départ, lu dans le fichier */
    public Equipement(Etat etat) {
        this.etat = etat;
    }

    /** @return true si l'équipement est ouvert */
    public boolean estOuvert() {
        return etat == Etat.OUVERT;
    }

    /** @param nouvelEtat nouvel état (ouverture ou fermeture) */
    public void changerEtat(Etat nouvelEtat) {
        this.etat = nouvelEtat;
    }

    /** @return l'état actuel */
    public Etat getEtat() {
        return etat;
    }
}
