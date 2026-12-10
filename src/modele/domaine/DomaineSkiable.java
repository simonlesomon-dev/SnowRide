package modele.domaine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.NoSuchElementException;

/**
 * Le graphe du domaine skiable : ses points (sommets) et ses liaisons (arcs).
 */
public class DomaineSkiable {

    private String nom;
    private ArrayList<Point> points = new ArrayList<>();              //points.get(i) a le numero i
    private HashMap<String, Point> pointsParId = new HashMap<>();     //"PT_SOMMET" donne le point
    private ArrayList<Liaison> liaisons = new ArrayList<>();

    public DomaineSkiable(String nom) {
        this.nom = nom;
    }

    /** Ajoute un point ; son numéro doit être égal au nombre de points déjà présents. */
    public void ajouterPoint(Point p) {
        points.add(p);
        pointsParId.put(p.getId(), p);
    }

    /** Ajoute une liaison et la range dans les listes de ses deux extrémités. */
    public void ajouterLiaison(Liaison l) {
        liaisons.add(l);
        l.getOrigine().ajouterSortante(l);
        l.getDestination().ajouterEntrante(l);
    }

    /**
     * @param id identifiant du point (ex : PT_FRONT)
     * @return le point correspondant
     * @throws NoSuchElementException si aucun point n'a cet identifiant
     */
    public Point trouverPoint(String id) {
        Point p = pointsParId.get(id);
        if (p == null) {
            throw new NoSuchElementException("Point introuvable : " + id);
        }
        return p;
    }

    /**
     * @param id identifiant de la liaison (ex : RM_TSD)
     * @return la liaison correspondante
     * @throws NoSuchElementException si aucune liaison n'a cet identifiant
     */
    public Liaison trouverLiaison(String id) {
        for (Liaison l : liaisons) {
            if (l.getId().equals(id)) return l;
        }
        throw new NoSuchElementException("Liaison introuvable : " + id);
    }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public ArrayList<Point> getPoints() { return points; }
    public ArrayList<Liaison> getLiaisons() { return liaisons; }
    public int nbPoints() { return points.size(); }
}
