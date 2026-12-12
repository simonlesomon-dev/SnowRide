package modele.domaine;
//ici on a tout se qui peut être ouvert ou fermé par un gestionnaire, donc les pistes et les remontées mécaniques

public abstract class Equipement {

    public enum Etat { 
        OUVERT, 
        FERME 
        }

    private Etat etat;

    public Equipement(Etat etat) {
        this.etat = etat;
    }


    public boolean estOuvert() {//true si ouvert
        return etat == Etat.OUVERT;
    }

    public void changerEtat(Etat nouvelEtat) {
        this.etat = nouvelEtat;
    }

//getters ici
    public Etat getEtat() {
        return etat;
    }
}
