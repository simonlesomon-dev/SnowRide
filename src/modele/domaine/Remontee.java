package modele.domaine;

/** Une remontée mécanique : une liaison qui monte, avec une capacité en skieurs par heure. */
public class Remontee extends Liaison {

    /** Les types de remontées du fichier. */
    public enum Type { TELESKI, TELESIEGE_FIXE, TELESIEGE_DEBRAYABLE, TELECABINE }

    private Type type;
    private int capaciteSkieursH;   //nombre max de skieurs transportes par heure

    public Remontee(String id, String nom, Point origine, Point destination,
                    int longueurM, int dureeSec, Etat etat, Type type, int capaciteSkieursH) {
        super(id, nom, origine, destination, longueurM, dureeSec, etat);
        this.type = type;
        this.capaciteSkieursH = capaciteSkieursH;
    }

    /**
     * Capacité utilisée quand le fichier n'en donne pas (hypothèse H29 du rendu 4).
     * @param type type de la remontée
     * @return capacité par défaut en skieurs par heure
     */
    public static int capaciteParDefaut(Type type) {
        switch (type) {
            case TELESKI: return 800;
            case TELESIEGE_FIXE: return 1200;
            case TELESIEGE_DEBRAYABLE: return 2200;
            default: return 2400;   //telecabine
        }
    }

    public Type getType() { return type; }
    public int getCapaciteSkieursH() { return capaciteSkieursH; }

    /** Sert aux stratégies d'amélioration : augmenter ou remplacer une remontée. */
    public void setCapaciteSkieursH(int capaciteSkieursH) {
        this.capaciteSkieursH = capaciteSkieursH;
    }

    @Override
    public String toString() {
        return getNom() + " (" + type + ")";
    }
}
