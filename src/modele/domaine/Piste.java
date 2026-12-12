package modele.domaine;
// ici une piste est un liaison et on lui associe un niveau de difficulté (verte, bleue, rouge, noire)
public class Piste extends Liaison {

    public enum Niveau { 
        VERTE, BLEUE, ROUGE, NOIRE 
        }

    private Niveau niveau;

    public Piste(String id, String nom, Point origine, Point destination, int longueurM, int dureeSec, Etat etat, Niveau niveau) {
        super(id, nom, origine, destination, longueurM, dureeSec, etat);
        this.niveau = niveau;
    }

    public Niveau getNiveau() { return niveau; }

    @Override
    public String toString() {
        return getNom() + " (" + niveau + ")";
    }
}
