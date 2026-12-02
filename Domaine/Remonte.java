package Domaine;

public class Remonte extends Liaison {
    public enum Type {
        TELESIÈGE,
        TÉLÉSKI
    }

    private Type type;
    int vitesse, attente, ouverture;
    public Remonte(int id, int origine, int destination, int longueur, int capacite, int sens, Type type) {
        super(id, origine, destination, longueur, capacite, sens);
        this.type = type;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    @Override
    public int dureeSec() {
        return 0; // à compléter
    }

    @Override
    public boolean estEmpruntableDepuis(Point p) {
        return false; // à compléter
    }
}