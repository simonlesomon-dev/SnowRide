package Domaine;

public abstract class Equipement {
    public enum Etat {
        OUVERT,
        FERME
    }

    private Etat etat;

    public Equipement(Etat etat) {
        this.etat = etat;
    }

    public void changerEtat(Etat nouvelEtat) {
        this.etat = nouvelEtat;
    }

    public boolean estOuvert() {
        return etat == Etat.OUVERT;
    }

    public Etat getEtat() {
        return etat;
    }
}