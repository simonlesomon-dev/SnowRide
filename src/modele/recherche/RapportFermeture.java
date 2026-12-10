package modele.recherche;

import java.util.ArrayList;

import modele.domaine.Point;

/** Résultat d'une analyse de fermeture : les deux listes de points touchés. */
public class RapportFermeture {

    private ArrayList<Point> devenusInaccessibles = new ArrayList<>();   //on ne peut plus y aller
    private ArrayList<Point> devenusSansRetour = new ArrayList<>();      //on y va mais on ne peut plus revenir

    public ArrayList<Point> getDevenusInaccessibles() { return devenusInaccessibles; }
    public ArrayList<Point> getDevenusSansRetour() { return devenusSansRetour; }

    /** @return true si la fermeture ne gêne aucun point */
    public boolean estSansConsequence() {
        return devenusInaccessibles.isEmpty() && devenusSansRetour.isEmpty();
    }
}
