package Domaine;

import java.util.HashSet;
import java.util.Set;

public class Zone {
    private int id;
    private Set<Point> points;

    public Zone(int id) {
        this.id = id;
        this.points = new HashSet<>();
    }

    public int getId() {
        return id;
    }

    public Set<Point> getPoints() {
        return points;
    }

    public void ajouterPoint(Point point) {
        points.add(point);
    }

    public boolean estIsolee() {
        for (Point point : points) {
            if (!point.getEntrant().isEmpty() || !point.getSortant().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
