package modele.recherche;

import java.util.ArrayList;

import modele.domaine.DomaineSkiable;
import modele.domaine.Liaison;
import modele.domaine.Piste;
import modele.domaine.Point;

//Version avec des tableaux dist, predLiaison et visite,
//complexité O(n² + m).

public class Dijkstra {

    private static final int INFINI = Integer.MAX_VALUE;

    public static Itineraire calculer(DomaineSkiable domaine, Point depart, Point arrivee, Piste.Niveau niveauMax) {
        int n = domaine.nbPoints();
        int[] dist = new int[n];//dist[i] : meilleure duree connue pour aller au point i
        Liaison[] predLiaison = new Liaison[n];//predLiaison[i] : liaison prise pour arriver au point i
        boolean[] visite = new boolean[n];//visite[i] : la duree du point i est definitive

        for (int i = 0; i < n; i++) {
            dist[i] = INFINI;
            predLiaison[i] = null;
            visite[i] = false;
        }
        dist[depart.getNumero()] = 0;

        for (int tour = 0; tour < n; tour++) {
            //1. choisir le point non visite qui a la plus petite duree
            int u = -1;
            for (int i = 0; i < n; i++) {
                if (!visite[i] && dist[i] != INFINI && (u == -1 || dist[i] < dist[u])) {
                    u = i;
                }
            }
            if (u == -1) break;//plus aucun point atteignable
            if (u == arrivee.getNumero()) break;//l arrivee est definitive, on a fini
            visite[u] = true;

            //mettre a jour les voisins de u
            for (Liaison l : domaine.getPoints().get(u).getSortantes()) {
                if (!estAcceptee(l, niveauMax)) continue;//liaison fermee ou piste trop dure
                int v = l.getDestination().getNumero();
                if (!visite[v] && dist[u] + l.getDureeSec() < dist[v]) {
                    dist[v] = dist[u] + l.getDureeSec();
                    predLiaison[v] = l;
                }
            }
        }

        if (dist[arrivee.getNumero()] == INFINI) return null;
        return new Itineraire(reconstruire(predLiaison, depart, arrivee));
    }

    public static boolean estAcceptee(Liaison l, Piste.Niveau niveauMax) {
        if (!l.estOuvert()) return false;
        if (l instanceof Piste) {
            Piste p = (Piste) l;   //transtypage : on sait que c est une piste
            return p.getNiveau().ordinal() <= niveauMax.ordinal();
        }
        return true;   //une remontee n a pas de niveau
    }

    private static ArrayList<Liaison> reconstruire(Liaison[] predLiaison, Point depart, Point arrivee) {
        ArrayList<Liaison> etapes = new ArrayList<>();
        Point courant = arrivee;
        while (courant != depart) {
            Liaison l = predLiaison[courant.getNumero()];
            etapes.add(0, l);//insertion en tete : la liste se lit du depart vers l arrivee
            courant = l.getOrigine();
        }
        return etapes;
    }
}
