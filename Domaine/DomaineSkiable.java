package Domaine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class DomaineSkiable {
    private Map<Integer, Point> points;
    private Map<Integer, Liaison> liaisons;
    private List<Zone> zones;

    public DomaineSkiable() {
        points = new HashMap<>();
        liaisons = new HashMap<>();
        zones = new ArrayList<>();
    }

    public Point trouverPoint(int id) {
        if (!points.containsKey(id)) {
            throw new NoSuchElementException("Point introuvable : " + id);
        }
        return points.get(id);
    }

    public Liaison trouverLiaison(int id) {
        if (!liaisons.containsKey(id)) {
            throw new NoSuchElementException("Liaison introuvable : " + id);
        }
        return liaisons.get(id);
    }

    public void ajouterPoint(Point point) {
        points.put(point.getId(), point);
    }

    public void ajouterLiaison(Liaison liaison) {
        liaisons.put(liaison.getId(), liaison);

        Point origine = trouverPoint(liaison.getOrigine());
        Point destination = trouverPoint(liaison.getDestination());
        origine.ajouterLiaisonSortante(liaison);
        destination.ajouterLiaisonEntrante(liaison);
    }

    public void ajouterZone(Zone zone) {
        zones.add(zone);
    }

    public Map<Integer, Point> getPoints() {
        return points;
    }

    public Map<Integer, Liaison> getLiaisons() {
        return liaisons;
    }

    public List<Zone> getZones() {
        return zones;
    }
}
