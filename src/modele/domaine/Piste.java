package modele.domaine;

/** Une piste : une liaison qui descend, avec un niveau de difficulté. */
public class Piste extends Liaison {

    /** Niveaux rangés du plus facile au plus difficile (l'ordre sert pour comparer). */
    public enum Niveau { VERTE, BLEUE, ROUGE, NOIRE }

    private Niveau niveau;

    public Piste(String id, String nom, Point origine, Point destination,
                 int longueurM, int dureeSec, Etat etat, Niveau niveau) {
        super(id, nom, origine, destination, longueurM, dureeSec, etat);
        this.niveau = niveau;
    }

    public Niveau getNiveau() { return niveau; }

    @Override
    public String toString() {
        return getNom() + " (" + niveau + ")";
    }
}
