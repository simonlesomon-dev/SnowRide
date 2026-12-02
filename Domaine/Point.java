package Domaine;

import java.util.ArrayList;

public class Point {

//attributs
    private int id;
    private int altitude;
    private int zone;
    private ArrayList<Liaison> entrant = new ArrayList<>();
    private ArrayList<Liaison> sortant = new ArrayList<>();

//constructeur

    public Point(int id, int altitude, int zone) {
        this.id = id;
        this.altitude = altitude;
        this.zone = zone;
    }


// ici les getters et setters
    public int getId() {
        return id;
    }

    public int getAltitude() {
        return altitude;
    }

    public int getZone() {
        return zone;
    }

    public ArrayList<Liaison> getEntrant() {
        return entrant;
    }

    public ArrayList<Liaison> getSortant() {
        return sortant;
    }

    public void ajouterLiaisonEntrante(Liaison liaison) {
        entrant.add(liaison);
    }

    public void ajouterLiaisonSortante(Liaison liaison) {
        sortant.add(liaison);
    }
}