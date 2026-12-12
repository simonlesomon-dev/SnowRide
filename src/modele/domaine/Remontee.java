package modele.domaine;

public class Remontee extends Liaison {

    public enum Type { 
        TELESKI, TELESIEGE_FIXE, TELESIEGE_DEBRAYABLE, TELECABINE 
        }

    private Type type;
    private int capaciteSkieursH;//nbs max de pelo par heure, pour calculer le débit de la station

    public Remontee(String id, String nom, Point origine, Point destination,
                    int longueurM, int dureeSec, Etat etat, Type type, int capaciteSkieursH) {
        super(id, nom, origine, destination, longueurM, dureeSec, etat);
        this.type = type;
        this.capaciteSkieursH = capaciteSkieursH;
    }

//si val par def si le fichier ne contient pas ces infos
    public static int capaciteParDefaut(Type type) {
        switch (type) {
            case TELESKI: return 800;
            case TELESIEGE_FIXE: return 1200;
            case TELESIEGE_DEBRAYABLE: return 2200;
            default: return 2400;//telecabine
        }
    }

    public Type getType() { 
        return type; 
        }
    public int getCapaciteSkieursH() { 
        return capaciteSkieursH; 
        }

//sert a augmenter la capacite d'une remontée si on veut simuler un changement de matériel
    public void setCapaciteSkieursH(int capaciteSkieursH) {
        this.capaciteSkieursH = capaciteSkieursH;
    }

    @Override //pour afficher le nom de la remonte/type
    public String toString() {
        return getNom() + " (" + type + ")";
    }
}
