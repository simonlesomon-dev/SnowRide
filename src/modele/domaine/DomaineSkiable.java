package modele.domaine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.NoSuchElementException;

// graph du sommet avec sommet et arc
public class DomaineSkiable {
    
    private String nom;
    private ArrayList<Point> points = new ArrayList<>();//points.get(i) a le numero i, liste des points du domaine
    private HashMap<String, Point> pointsParId = new HashMap<>();//on stocke les points par leur identifiant pour les retrouver rapidement
    private ArrayList<Liaison> liaisons = new ArrayList<>();//liste des arretes du domaine (genre piste) ou remontée mécanique
    
    public DomaineSkiable(String nom) {
        this.nom = nom;
    }

    public void ajouterPoint(Point p) {
        points.add(p);
        pointsParId.put(p.getId(), p);
    }

    public void ajouterLiaison(Liaison l) {
        liaisons.add(l);
        l.getOrigine().ajouterSortante(l);
        l.getDestination().ajouterEntrante(l);
    }

    public Point trouverPoint(String id) {
        Point p = pointsParId.get(id);
        if (p == null) {
            throw new NoSuchElementException("Point introuvable : " + id);
        }
        return p;
    }
/*
// methode a suprimer prcq on retrouve les liaisons par les points
    public Liaison trouverLiaison(String id) { 
        for (Liaison l : liaisons) {
            if (l.getId().equals(id)) return l;
        }
        throw new NoSuchElementException("Liaison introuvable : " + id);
    }
*/
//section des getters et setters
    public String getNom() { 
        return nom; 
        }

    public void setNom(String nom) { 
        this.nom = nom; 
        }
    public ArrayList<Point> getPoints() { 
        return points; 
        }
    public ArrayList<Liaison> getLiaisons() { 
        return liaisons; 
        }
    public int nbPoints() { 
        return points.size(); 
        }
}
