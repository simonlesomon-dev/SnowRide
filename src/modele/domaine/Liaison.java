package modele.domaine;

public abstract class Liaison extends Equipement {

    private String id;
    private String nom;
    private Point origine;
    private Point destination;
    private int longueurM;
    private int dureeSec;   //calculee une seule fois au chargement du fichier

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

    public String getId() { 
        return id; 
        }
    public String getNom() { 
        return nom; 
        }
    public Point getOrigine() { 
        return origine; 
        }
    public Point getDestination() { 
        return destination; 
        }
    public int getLongueurM() { 
        return longueurM; 
        }
    public int getDureeSec() { 
        return dureeSec; 
        }

    @Override// redefinition de toString pour afficher le nom de la liaison
    public String toString() {
        return nom;
    }
}
