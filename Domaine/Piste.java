package Domaine;

public class Piste extends Liaison {
    public enum Niveau { //c comme en C les enumeration, comme ca on peut faire Piste.Niveau.VERT, Piste.Niveau.BLEU blabla
        VERT,
        BLEU,
        ROUGE,
        NOIR
    }

    private Niveau niveau; 
//constructeur
    public Piste(int id, int origine, int destination, int longueur, int capacite, int sens, Niveau niveau) {
        super(id, origine, destination, longueur, capacite, sens);
        this.niveau = niveau;
    }

//getters et setters
    public Niveau getNiveau() {
        return niveau;
    }

    public void setNiveau(Niveau niveau) {
        this.niveau = niveau;
    }
//ici les methodes abstraites de Liaison
    @Override
    public int dureeSec() {
        return 0;
    }

    @Override
    public boolean estEmpruntableDepuis(Point p) {
        return false;//a completer
    }
}