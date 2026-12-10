package vue;

import java.util.ArrayList;
import java.util.Scanner;

import modele.domaine.Liaison;
import modele.domaine.Piste;
import modele.domaine.Point;
import modele.domaine.Remontee;
import modele.recherche.FlotMaximum;
import modele.recherche.Itineraire;
import modele.recherche.RapportFermeture;
import modele.recherche.Saturation;

/**
 * La vue (MVC) : tout ce qui s'affiche et tout ce qui se tape au clavier.
 * Aucune classe du modèle ne la connaît : on peut la remplacer par une interface graphique
 * sans toucher au modèle.
 */
public class VueConsole {

    private Scanner clavier = new Scanner(System.in);

    // ---------- saisies ----------

    /** Affiche un menu et redemande tant que la réponse n'est pas un numéro valide. */
    public int choisir(String titre, String[] options) {
        System.out.println("\n=== " + titre + " ===");
        for (int i = 0; i < options.length; i++) {
            System.out.println("  " + (i + 1) + ". " + options[i]);
        }
        System.out.println("  0. Retour / quitter");
        return lireEntier("Votre choix : ", 0, options.length);
    }

    /** Lit un entier entre min et max ; une lettre ou une ligne vide ne fait pas planter le programme. */
    public int lireEntier(String question, int min, int max) {
        while (true) {
            System.out.print(question);
            String ligne = clavier.nextLine().trim();
            try {
                int n = Integer.parseInt(ligne);
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException e) {
                //pas un nombre : on redemande
            }
            System.out.println("Saisie invalide, entrez un nombre entre " + min + " et " + max + ".");
        }
    }

    public String lireTexte(String question) {
        System.out.print(question);
        return clavier.nextLine().trim();
    }

    /** Fait choisir un point dans la liste ; renvoie null si l'usager tape 0. */
    public Point choisirPoint(String question, ArrayList<Point> points) {
        System.out.println(question);
        for (int i = 0; i < points.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + points.get(i).getNom() + " (" + points.get(i).getAltitudeM() + " m)");
        }
        int n = lireEntier("Numéro du point (0 pour annuler) : ", 0, points.size());
        return n == 0 ? null : points.get(n - 1);
    }

    /** Fait choisir une liaison dans la liste ; renvoie null si l'usager tape 0. */
    public Liaison choisirLiaison(String question, ArrayList<? extends Liaison> liaisons) {
        System.out.println(question);
        for (int i = 0; i < liaisons.size(); i++) {
            Liaison l = liaisons.get(i);
            System.out.println("  " + (i + 1) + ". " + l + " [" + l.getEtat() + "]");
        }
        int n = lireEntier("Numéro (0 pour annuler) : ", 0, liaisons.size());
        return n == 0 ? null : liaisons.get(n - 1);
    }

    public Piste.Niveau choisirNiveau() {
        Piste.Niveau[] niveaux = Piste.Niveau.values();
        System.out.println("Niveau maximal accepté :");
        for (int i = 0; i < niveaux.length; i++) System.out.println("  " + (i + 1) + ". " + niveaux[i]);
        return niveaux[lireEntier("Votre choix : ", 1, niveaux.length) - 1];
    }

    // ---------- affichages ----------

    public void afficherMessage(String message) {
        System.out.println(message);
    }

    public void afficherLiaisons(String titre, ArrayList<Liaison> liaisons) {
        System.out.println("\n--- " + titre + " ---");
        if (liaisons.isEmpty()) System.out.println("  (aucune)");
        for (Liaison l : liaisons) {
            String infos = l + " : " + l.getOrigine() + " -> " + l.getDestination() + ", " + duree(l.getDureeSec());
            if (l instanceof Remontee) infos += ", " + ((Remontee) l).getCapaciteSkieursH() + " skieurs/h";
            System.out.println("  " + infos);
        }
    }

    public void afficherItineraire(String titre, Itineraire it) {
        System.out.println("\n--- " + titre + " ---");
        if (it == null) {
            System.out.println("  Aucun itinéraire possible.");
            return;
        }
        int numero = 1;
        for (Liaison l : it.getEtapes()) {
            System.out.println("  " + numero + ". " + l + " : " + l.getOrigine() + " -> " + l.getDestination()
                    + " (" + duree(l.getDureeSec()) + ")");
            numero++;
        }
        System.out.println("  Durée totale : " + duree(it.dureeTotaleSec()) + ", " + it.nbDescentes()
                + " descente(s), niveau max " + it.niveauMax());
    }

    public void afficherRapportFermeture(Liaison l, RapportFermeture r) {
        System.out.println("\n--- Si on ferme " + l.getNom() + " ---");
        if (r.estSansConsequence()) {
            System.out.println("  Aucune conséquence : tous les points restent accessibles avec retour.");
            return;
        }
        System.out.println("  Devenus inaccessibles : " + texte(r.getDevenusInaccessibles()));
        System.out.println("  Devenus sans retour   : " + texte(r.getDevenusSansRetour()));
    }

    public void afficherFlot(Point source, Point puits, FlotMaximum f) {
        System.out.println("\n--- Capacité de " + source + " vers " + puits + " ---");
        if (f.getValeur() == 0) {
            System.out.println("  0 skieur/h : aucun chemin ouvert.");
            return;
        }
        if (f.getGoulots().isEmpty()) {
            System.out.println("  Accessible uniquement par des pistes : pas de limite.");
            return;
        }
        System.out.println("  Flot maximum : " + f.getValeur() + " skieurs/h");
        System.out.println("  Goulots (coupe minimale) : " + f.getGoulots());
        System.out.println("  Augmenter un goulot augmente la capacité ; augmenter une autre remontée ne sert à rien.");
    }

    public void afficherTaux(Itineraire it, int skieursParHeure) {
        System.out.println("\n--- Sollicitation pour " + skieursParHeure + " skieurs/h ---");
        boolean aucune = true;
        for (Liaison l : it.getEtapes()) {
            if (l instanceof Remontee) {
                Remontee r = (Remontee) l;
                int taux = Saturation.tauxPourcent(r, skieursParHeure);
                System.out.println("  " + r.getNom() + " : " + taux + " % de " + r.getCapaciteSkieursH()
                        + " skieurs/h -> " + Saturation.statut(taux));
                aucune = false;
            }
        }
        if (aucune) System.out.println("  Aucune remontée sur cet itinéraire.");
    }

    public void afficherJournal(ArrayList<String> journal) {
        System.out.println("\n--- Journal des signalements ---");
        if (journal.isEmpty()) System.out.println("  (vide)");
        for (String ligne : journal) System.out.println("  " + ligne);
    }

    /** 660 secondes donne "11 min 00 s". */
    private String duree(int secondes) {
        return (secondes / 60) + " min " + String.format("%02d", secondes % 60) + " s";
    }

    private String texte(ArrayList<Point> points) {
        return points.isEmpty() ? "aucun" : points.toString();
    }
}
