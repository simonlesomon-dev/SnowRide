package donnees;

/**
 * Levée quand un fichier de domaine est absent, vide ou contient une erreur.
 * Le message dit où est l'erreur, par exemple : ligne 39 [PISTES] : niveau inconnu VIOLETTE
 */
public class DonneesInvalidesException extends Exception {

    public DonneesInvalidesException(String message) {
        super(message);
    }
}
