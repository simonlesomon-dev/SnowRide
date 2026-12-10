package modele.recherche;

import modele.domaine.DomaineSkiable;
import modele.domaine.Equipement.Etat;
import modele.domaine.Liaison;
import modele.domaine.Point;

/**
 * Conséquences de la fermeture d'une liaison sur l'accessibilité du domaine (F4).
 * On compare 4 parcours : BFS et DFS avant la fermeture, BFS et DFS après.
 */
public class AnalyseFermeture {

    /**
     * Simule la fermeture : la liaison est fermée le temps du calcul, puis remise dans son état.
     * @param domaine  le graphe
     * @param aFermer  la liaison dont on étudie la fermeture
     * @param ref      point de référence, en général le front de neige
     * @return les points devenus inaccessibles et ceux devenus sans retour
     */
    public static RapportFermeture analyser(DomaineSkiable domaine, Liaison aFermer, Point ref) {
        //avant la fermeture
        boolean[] allerAvant = Atteignabilite.descendants(domaine, ref);
        boolean[] retourAvant = Atteignabilite.ascendants(domaine, ref);

        //on ferme le temps du calcul
        Etat etatInitial = aFermer.getEtat();
        aFermer.changerEtat(Etat.FERME);
        boolean[] allerApres = Atteignabilite.descendants(domaine, ref);
        boolean[] retourApres = Atteignabilite.ascendants(domaine, ref);
        aFermer.changerEtat(etatInitial);   //simulation : on remet comme avant

        //on compare avant et apres
        RapportFermeture rapport = new RapportFermeture();
        for (Point p : domaine.getPoints()) {
            int i = p.getNumero();
            if (allerAvant[i] && !allerApres[i]) {
                rapport.getDevenusInaccessibles().add(p);
            } else if (allerApres[i] && retourAvant[i] && !retourApres[i]) {
                rapport.getDevenusSansRetour().add(p);
            }
        }
        return rapport;
    }
}
