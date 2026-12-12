package modele.recherche;

import java.util.LinkedList;

import modele.domaine.DomaineSkiable;
import modele.domaine.Liaison;
import modele.domaine.Point;

//Complexité : O(n + m), chaque point et chaque liaison sont vus une seule fois.
 
public class Atteignabilite {

    public static boolean[] descendants(DomaineSkiable domaine, Point ref) {
        boolean[] atteint = new boolean[domaine.nbPoints()];
        LinkedList<Point> file = new LinkedList<>();

        atteint[ref.getNumero()] = true;//on marque le point des qu on le decouvre
        file.addLast(ref);//enfiler a la fin

        while (!file.isEmpty()) {
            Point courant = file.removeFirst();//defiler le premier arrive
            for (Liaison l : courant.getSortantes()) {
                if (!l.estOuvert()) continue;//liaison fermee : on ne passe pas
                Point suivant = l.getDestination();
                if (!atteint[suivant.getNumero()]) {
                    atteint[suivant.getNumero()] = true;
                    file.addLast(suivant);
                }
            }
        }
        return atteint;
    }

    public static boolean[] ascendants(DomaineSkiable domaine, Point ref) {
        boolean[] atteint = new boolean[domaine.nbPoints()];
        LinkedList<Point> pile = new LinkedList<>();

        atteint[ref.getNumero()] = true;
        pile.addFirst(ref);//on empile le point de reference

        while (!pile.isEmpty()) {
            Point courant = pile.removeFirst();//depiler le dernier arrive
            for (Liaison l : courant.getEntrantes()) {
                if (!l.estOuvert()) continue;
                Point precedent = l.getOrigine();//on remonte la liaison a l envers
                if (!atteint[precedent.getNumero()]) {
                    atteint[precedent.getNumero()] = true;
                    pile.addFirst(precedent);
                }
            }
        }
        return atteint;
    }
}
