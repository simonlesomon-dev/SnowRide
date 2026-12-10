package modele.domaine;

import java.util.ArrayList;

/**
 * Un sommet du graphe : un lieu du domaine (sommet, col, front de neige...).
 * Il connaît ses liaisons sortantes et entrantes : c'est la liste de successeurs du cours.
 */
public class Point {

    private int numero;      //0, 1, 2... sert d indice dans les tableaux des algos
    private String id;       //identifiant du fichier, ex PT_SOMMET
    private String nom;
    private int altitudeM;
    private String zone;
    private ArrayList<Liaison> sortantes = new ArrayList<>();
    private ArrayList<Liaison> entrantes = new ArrayList<>();

    public Point(int numero, String id, String nom, int altitudeM, String zone) {
        this.numero = numero;
        this.id = id;
        this.nom = nom;
        this.altitudeM = altitudeM;
        this.zone = zone;
    }

    public int getNumero() { return numero; }
    public String getId() { return id; }
    public String getNom() { return nom; }
    public int getAltitudeM() { return altitudeM; }
    public String getZone() { return zone; }
    public ArrayList<Liaison> getSortantes() { return sortantes; }
    public ArrayList<Liaison> getEntrantes() { return entrantes; }

    public void ajouterSortante(Liaison l) { sortantes.add(l); }
    public void ajouterEntrante(Liaison l) { entrantes.add(l); }

    @Override
    public String toString() {
        return nom;
    }
}
