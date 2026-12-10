package donnees;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;

import modele.domaine.DomaineSkiable;
import modele.domaine.Equipement.Etat;
import modele.domaine.Piste;
import modele.domaine.Point;
import modele.domaine.Remontee;

/**
 * Lit un fichier texte de domaine skiable et construit le graphe.
 * Format : sections @NOM, puis une ligne de titres, puis une ligne par objet, colonnes séparées par « ; ».
 */
public class LecteurFichier {

    /** Les 7 sections obligatoires du fichier. */
    private static final String[] SECTIONS = {"DOMAINE", "PARAMETRES", "ZONES", "POINTS", "PISTES", "REMONTEES", "SERVICES"};

    private DomaineSkiable domaine;
    private HashMap<String, Double> vitesses;   //"vitesse.ROUGE" donne 6.0
    private HashSet<String> idsDejaVus;         //pour reperer un identifiant en double
    private int numeroLigne;
    private String section;

    /**
     * @param chemin chemin du fichier à lire
     * @return le domaine construit
     * @throws DonneesInvalidesException si le fichier est absent ou contient une erreur
     */
    public DomaineSkiable lire(String chemin) throws DonneesInvalidesException {
        domaine = new DomaineSkiable(chemin);
        vitesses = new HashMap<>();
        idsDejaVus = new HashSet<>();
        numeroLigne = 0;
        section = "";
        HashSet<String> sectionsVues = new HashSet<>();

        Scanner sc;
        try {
            sc = new Scanner(new File(chemin), "UTF-8");
        } catch (FileNotFoundException e) {
            throw new DonneesInvalidesException("fichier introuvable : " + chemin);
        }

        try {   //try finally : le fichier est ferme meme si une erreur est lancee au milieu
            boolean ligneDeTitres = false;
            while (sc.hasNextLine()) {
                String ligne = sc.nextLine().trim();
                numeroLigne++;
                if (ligne.isEmpty() || ligne.startsWith("#")) continue;   //ligne vide ou commentaire

                if (ligne.startsWith("@")) {        //debut d une nouvelle section
                    section = ligne.substring(1);   //"@PISTES" devient "PISTES"
                    sectionsVues.add(section);
                    ligneDeTitres = true;
                    continue;
                }
                if (ligneDeTitres) {                //la ligne juste apres @NOM donne les titres des colonnes
                    ligneDeTitres = false;
                    continue;
                }
                String[] col = ligne.split(";", -1);   //-1 pour garder les colonnes vides de la fin
                lireLigne(col);
            }
        } finally {
            sc.close();
        }

        for (String s : SECTIONS) {
            if (!sectionsVues.contains(s)) {
                throw new DonneesInvalidesException("section @" + s + " absente");
            }
        }
        return domaine;
    }

    /** Envoie la ligne à la bonne méthode selon la section en cours. */
    private void lireLigne(String[] col) throws DonneesInvalidesException {
        switch (section) {
            case "DOMAINE":
                verifierColonnes(col, 2);
                if (col[0].equals("nom")) domaine.setNom(col[1]);   //nom affiche dans les menus
                break;
            case "PARAMETRES":
                verifierColonnes(col, 2);
                vitesses.put(col[0], lireDecimal(col[1], col[0]));
                break;
            case "ZONES":
                verifierColonnes(col, 2);
                verifierIdUnique(col[0]);
                break;
            case "POINTS":
                lirePoint(col);
                break;
            case "PISTES":
                lirePiste(col);
                break;
            case "REMONTEES":
                lireRemontee(col);
                break;
            case "SERVICES":
                verifierColonnes(col, 5);
                verifierIdUnique(col[0]);
                break;
            default:
                throw erreur("section inconnue @" + section);
        }
    }

    /** id;nom;altitudeM;zone;type */
    private void lirePoint(String[] col) throws DonneesInvalidesException {
        verifierColonnes(col, 5);
        verifierIdUnique(col[0]);
        int altitude = lireEntier(col[2], "altitudeM");
        int numero = domaine.nbPoints();   //le prochain numero libre : 0, 1, 2...
        domaine.ajouterPoint(new Point(numero, col[0], col[1], altitude, col[3]));
    }

    /** id;nom;origine;destination;longueurM;niveau;etat */
    private void lirePiste(String[] col) throws DonneesInvalidesException {
        verifierColonnes(col, 7);
        verifierIdUnique(col[0]);
        Point origine = lirePointExistant(col[2]);
        Point destination = lirePointExistant(col[3]);
        int longueur = lireLongueur(col[4]);
        Piste.Niveau niveau;
        try {
            niveau = Piste.Niveau.valueOf(col[5]);   //transforme le texte ROUGE en Piste.Niveau.ROUGE
        } catch (IllegalArgumentException e) {
            throw erreur("niveau inconnu " + col[5]);
        }
        Etat etat = lireEtat(col[6]);
        if (destination.getAltitudeM() > origine.getAltitudeM()) {
            throw erreur(col[0] + " monte de " + origine.getAltitudeM() + " à " + destination.getAltitudeM() + " m");
        }
        int duree = (int) Math.round(longueur / vitesse("vitesse." + niveau));
        domaine.ajouterLiaison(new Piste(col[0], col[1], origine, destination, longueur, duree, etat, niveau));
    }

    /** id;nom;origine;destination;longueurM;type;attenteSec;sens;etat;ouverture;fermeture[;capaciteSkieursH] */
    private void lireRemontee(String[] col) throws DonneesInvalidesException {
        if (col.length != 11 && col.length != 12) {
            throw erreur("11 colonnes attendues, " + col.length + " trouvées");
        }
        verifierIdUnique(col[0]);
        Point origine = lirePointExistant(col[2]);
        Point destination = lirePointExistant(col[3]);
        if (origine == destination) throw erreur("origine = destination");
        int longueur = lireLongueur(col[4]);
        Remontee.Type type;
        try {
            type = Remontee.Type.valueOf(col[5]);
        } catch (IllegalArgumentException e) {
            throw erreur("type de remontée inconnu " + col[5]);
        }
        int attente = lireEntier(col[6], "attenteSec");
        String sens = col[7];
        if (!sens.equals("MONTEE") && !sens.equals("DOUBLE")) throw erreur("sens inconnu " + sens);
        Etat etat = lireEtat(col[8]);
        //col[9] et col[10] : horaires, on ne les gere pas (hypothese : ouverte toute la journee)
        int capacite = Remontee.capaciteParDefaut(type);
        if (col.length == 12 && !col[11].isEmpty()) {
            capacite = lireEntier(col[11], "capaciteSkieursH");
            if (capacite <= 0) throw erreur("capaciteSkieursH doit être > 0 (" + capacite + ")");
        }

        int duree = (int) Math.round(longueur / vitesse("vitesse." + type)) + attente;
        domaine.ajouterLiaison(new Remontee(col[0], col[1], origine, destination, longueur, duree, etat, type, capacite));
        if (sens.equals("DOUBLE")) {   //on peut aussi la prendre pour descendre : on ajoute l arc inverse
            domaine.ajouterLiaison(new Remontee(col[0] + "_RETOUR", col[1] + " (descente)", destination, origine,
                    longueur, duree, etat, type, capacite));
        }
    }

    // ---------- petites méthodes de vérification ----------

    private void verifierColonnes(String[] col, int attendu) throws DonneesInvalidesException {
        if (col.length != attendu) {
            throw erreur(attendu + " colonnes attendues, " + col.length + " trouvées");
        }
    }

    private void verifierIdUnique(String id) throws DonneesInvalidesException {
        if (!idsDejaVus.add(id)) {   //add renvoie false si l id etait deja dans le set
            throw erreur("identifiant " + id + " déjà utilisé");
        }
    }

    private Point lirePointExistant(String id) throws DonneesInvalidesException {
        try {
            return domaine.trouverPoint(id);
        } catch (java.util.NoSuchElementException e) {
            throw erreur("point inconnu " + id);
        }
    }

    private int lireLongueur(String texte) throws DonneesInvalidesException {
        int longueur = lireEntier(texte, "longueurM");
        if (longueur <= 0) throw erreur("longueurM doit être > 0 (" + longueur + ")");
        return longueur;
    }

    private Etat lireEtat(String texte) throws DonneesInvalidesException {
        try {
            return Etat.valueOf(texte);
        } catch (IllegalArgumentException e) {
            throw erreur("état inconnu " + texte);
        }
    }

    private int lireEntier(String texte, String colonne) throws DonneesInvalidesException {
        try {
            return Integer.parseInt(texte);
        } catch (NumberFormatException e) {
            throw erreur(colonne + " n'est pas un entier (" + texte + ")");
        }
    }

    private double lireDecimal(String texte, String colonne) throws DonneesInvalidesException {
        try {
            return Double.parseDouble(texte);
        } catch (NumberFormatException e) {
            throw erreur(colonne + " n'est pas un nombre (" + texte + ")");
        }
    }

    private double vitesse(String cle) throws DonneesInvalidesException {
        Double v = vitesses.get(cle);
        if (v == null || v <= 0) throw erreur("paramètre " + cle + " absent ou nul");
        return v;
    }

    /** Fabrique l'exception avec le numéro de ligne et la section. */
    private DonneesInvalidesException erreur(String message) {
        return new DonneesInvalidesException("ligne " + numeroLigne + " [" + section + "] : " + message);
    }
}
