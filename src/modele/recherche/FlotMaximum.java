package modele.recherche;

import java.util.ArrayList;
import java.util.LinkedList;

import modele.domaine.DomaineSkiable;
import modele.domaine.Liaison;
import modele.domaine.Point;
import modele.domaine.Remontee;

/**
 * Nouveau besoin du rendu 4 : combien de skieurs par heure peuvent aller d'un point à un autre ?
 * Ford-Fulkerson (chapitre 7) : tant qu'il existe un chemin où il reste de la place
 * (chemin augmentant, trouvé par un BFS), on envoie dessus autant de skieurs que son maillon le plus faible.
 * Hypothèses : une remontée ouverte a la capacité de sa fiche, une piste ouverte a une capacité infinie (H26),
 * une liaison fermée a une capacité nulle.
 * Le réseau est une matrice n x n de capacités : les liaisons parallèles s'additionnent dans la même case.
 * Complexité : O(n² x valeur du flot) au pire ; avec un BFS, O(n x m²) (Edmonds-Karp).
 */
public class FlotMaximum {

    private static final int INFINI = 1000000;   //assez grand pour ne jamais limiter, sans debordement

    private int valeur;                                    //nombre max de skieurs par heure
    private ArrayList<Remontee> goulots = new ArrayList<>();   //remontees de la coupe minimale

    public int getValeur() { return valeur; }
    public ArrayList<Remontee> getGoulots() { return goulots; }

    /**
     * @param domaine le graphe
     * @param source  point de départ des skieurs (en général le front de neige)
     * @param puits   point que les skieurs veulent atteindre
     * @return le résultat : valeur du flot et goulots d'étranglement
     */
    public static FlotMaximum calculer(DomaineSkiable domaine, Point source, Point puits) {
        int n = domaine.nbPoints();
        int s = source.getNumero();
        int t = puits.getNumero();

        //1. matrice des capacites restantes (graphe residuel)
        int[][] reste = new int[n][n];
        for (Liaison l : domaine.getLiaisons()) {
            if (!l.estOuvert()) continue;
            int u = l.getOrigine().getNumero();
            int v = l.getDestination().getNumero();
            if (l instanceof Remontee) {
                reste[u][v] += ((Remontee) l).getCapaciteSkieursH();
            } else {
                reste[u][v] = INFINI;   //une piste ne bouche jamais
            }
        }

        //2. tant qu il existe un chemin augmentant, on augmente le flot
        FlotMaximum resultat = new FlotMaximum();
        int[] parent = new int[n];
        while (cheminAugmentant(reste, s, t, parent)) {
            //2a. le maillon le plus faible du chemin
            int ajout = INFINI;
            for (int v = t; v != s; v = parent[v]) {
                ajout = Math.min(ajout, reste[parent[v]][v]);
            }
            if (ajout >= INFINI) {   //chemin uniquement fait de pistes : pas de limite
                resultat.valeur = INFINI;
                return resultat;
            }
            //2b. on envoie les skieurs : moins de place dans le sens du chemin, plus dans l autre sens
            for (int v = t; v != s; v = parent[v]) {
                reste[parent[v]][v] -= ajout;
                reste[v][parent[v]] += ajout;   //arc arriere : permet de corriger un mauvais choix plus tard
            }
            resultat.valeur += ajout;
        }

        //3. coupe minimale : les points encore atteignables d un cote, les autres de l autre.
        //les remontees qui passent du premier cote au second sont pleines : ce sont les goulots
        boolean[] atteint = new boolean[n];
        cheminAugmentant(reste, s, -1, parent, atteint);
        for (Liaison l : domaine.getLiaisons()) {
            if (l instanceof Remontee && l.estOuvert()
                    && atteint[l.getOrigine().getNumero()] && !atteint[l.getDestination().getNumero()]) {
                resultat.goulots.add((Remontee) l);
            }
        }
        return resultat;
    }

    /** BFS dans le graphe résiduel : true si on peut aller de s à t en passant par des cases > 0. */
    private static boolean cheminAugmentant(int[][] reste, int s, int t, int[] parent) {
        return cheminAugmentant(reste, s, t, parent, new boolean[reste.length]);
    }

    /** Même BFS, qui remplit aussi atteint[] (sert pour la coupe minimale). */
    private static boolean cheminAugmentant(int[][] reste, int s, int t, int[] parent, boolean[] atteint) {
        LinkedList<Integer> file = new LinkedList<>();
        atteint[s] = true;
        file.addLast(s);                          //enfiler a la fin
        while (!file.isEmpty()) {
            int u = file.removeFirst();           //defiler le premier
            for (int v = 0; v < reste.length; v++) {
                if (!atteint[v] && reste[u][v] > 0) {   //il reste de la place de u vers v
                    atteint[v] = true;
                    parent[v] = u;
                    if (v == t) return true;
                    file.addLast(v);
                }
            }
        }
        return false;
    }
}
