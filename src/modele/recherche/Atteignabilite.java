package modele.recherche;

import java.util.LinkedList;

import modele.domaine.DomaineSkiable;
import modele.domaine.Liaison;
import modele.domaine.Point;

/**
 * Quels points sont reliés à un point de référence, en n'utilisant que les liaisons ouvertes ?
 * Les deux parcours du chapitre 4, avec une LinkedList (liste chaînée à double ancrage, activité 9).
 * Complexité : O(n + m), chaque point et chaque liaison sont vus une seule fois.
 */
public class Atteignabilite {

    /**
     * Parcours en largeur (BFS) : les points où l'on peut aller depuis ref.
     * La LinkedList sert de FILE : on ajoute à la fin, on retire au début.
     * @return atteint[i] vaut true si le point numéro i est atteignable depuis ref
     */
    public static boolean[] descendants(DomaineSkiable domaine, Point ref) {
        boolean[] atteint = new boolean[domaine.nbPoints()];
        LinkedList<Point> file = new LinkedList<>();

        atteint[ref.getNumero()] = true;   //on marque le point des qu on le decouvre
        file.addLast(ref);                 //enfiler a la fin

        while (!file.isEmpty()) {
            Point courant = file.removeFirst();   //defiler le premier arrive
            for (Liaison l : courant.getSortantes()) {
                if (!l.estOuvert()) continue;     //liaison fermee : on ne passe pas
                Point suivant = l.getDestination();
                if (!atteint[suivant.getNumero()]) {
                    atteint[suivant.getNumero()] = true;
                    file.addLast(suivant);
                }
            }
        }
        return atteint;
    }

    /**
     * Parcours en profondeur (DFS) : les points d'où l'on peut revenir à ref.
     * On remonte les liaisons à l'envers (entrantes) : c'est le graphe transposé.
     * La LinkedList sert de PILE : on ajoute au début, on retire au début.
     * @return atteint[i] vaut true si on peut aller du point numéro i jusqu'à ref
     */
    public static boolean[] ascendants(DomaineSkiable domaine, Point ref) {
        boolean[] atteint = new boolean[domaine.nbPoints()];
        LinkedList<Point> pile = new LinkedList<>();

        atteint[ref.getNumero()] = true;
        pile.addFirst(ref);                //empiler au debut

        while (!pile.isEmpty()) {
            Point courant = pile.removeFirst();   //depiler le dernier arrive
            for (Liaison l : courant.getEntrantes()) {
                if (!l.estOuvert()) continue;
                Point precedent = l.getOrigine();  //on remonte la liaison a l envers
                if (!atteint[precedent.getNumero()]) {
                    atteint[precedent.getNumero()] = true;
                    pile.addFirst(precedent);
                }
            }
        }
        return atteint;
    }
}
