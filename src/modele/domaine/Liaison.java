package modele.domaine;

/**
 * Un arc du graphe : une piste ou une remontée, d'un point vers un autre.
 * Le poids utilisé par Dijkstra est la durée en secondes.
 */
public abstract class Liaison extends Equipement {

    private String id;
    private String nom;
    private Point origine;
    private Point destination;
    private int longueurM;
    private int dureeSec;   //calculee une seule fois au chargement du fichier

    /**
     * @param id          identifiant du fichier (ex : PS_ROUGE)
     * @param nom         nom affiché
     * @param origine     point de départ de l'arc
     * @param destination point d'arrivée de l'arc
     * @param longueurM   longueur en mètres
     * @param dureeSec    durée pour parcourir la liaison, en secondes
     * @param etat        ouverte ou fermée
     */
    public Liaison(String id, String nom, Point origine, Point destination,
                   int longueurM, int dureeSec, Etat etat) {
        super(etat);
        this.id = id;
        this.nom = nom;
        this.origine = origine;
        this.destination = destination;
        this.longueurM = longueurM;
        this.dureeSec = dureeSec;
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public Point getOrigine() { return origine; }
    public Point getDestination() { return destination; }
    public int getLongueurM() { return longueurM; }
    public int getDureeSec() { return dureeSec; }

    @Override
    public String toString() {
        return nom;
    }
}
