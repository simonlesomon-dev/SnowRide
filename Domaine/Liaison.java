package Domaine;

public abstract class Liaison {
    private int id, origine, destination, longueur, capacite, sens;

//constructeur
    public Liaison(int id, int origine, int destination, int longueur, int capacite, int sens) {
        this.id = id;
        this.origine = origine;
        this.destination = destination;
        this.longueur = longueur;
        this.capacite = capacite;
        this.sens = sens;
    }
    // La durée dépend du type de liaison (téléski, piste, etc.).
    public abstract int dureeSec();

    public abstract boolean estEmpruntableDepuis(Point p);

    public int getId() {
        return id;
    }

    public int getOrigine() {
        return origine;
    }

    public int getDestination() {
        return destination;
    }

    public int getLongueur() {
        return longueur;
    }

    public int getCapacite() {
        return capacite;
    }

    public int getSens() {
        return sens;
    }
}