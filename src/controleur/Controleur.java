package controleur;

import java.io.File;
import java.util.Arrays;
import java.util.ArrayList;

import donnees.DonneesInvalidesException;
import donnees.LecteurFichier;
import modele.domaine.DomaineSkiable;
import modele.domaine.Equipement.Etat;
import modele.domaine.Liaison;
import modele.domaine.Piste;
import modele.domaine.Point;
import modele.domaine.Remontee;
import modele.gestion.GestionDomaine;
import modele.recherche.AnalyseFermeture;
import modele.recherche.BoucleDeGlisse;
import modele.recherche.Dijkstra;
import modele.recherche.FlotMaximum;
import modele.recherche.Itineraire;
import modele.recherche.Multicritere;
import vue.VueConsole;

/**
 * Le contrôleur (MVC) : il lit le choix de l'utilisateur dans la vue,
 * appelle le bon traitement du modèle, puis demande à la vue d'afficher le résultat.
 */
public class Controleur {

    private VueConsole vue;
    private String dossierDonnees;
    private GestionDomaine gestion;         //contient le domaine charge

    public Controleur(VueConsole vue, String dossierDonnees) {
        this.vue = vue;
        this.dossierDonnees = dossierDonnees;
    }

    /** Boucle principale : choisir un domaine, puis un rôle. */
    public void lancer() {
        vue.afficherMessage("Bienvenue sur SnowRide");
        if (!chargerDomaine()) return;
        while (true) {
            int choix = vue.choisir("Domaine : " + domaine().getNom(),
                    new String[]{"Borne usager", "Espace gestionnaire", "Changer de domaine"});
            if (choix == 0) {
                vue.afficherMessage("Au revoir !");
                return;
            } else if (choix == 1) {
                menuUsager();
            } else if (choix == 2) {
                menuGestionnaire();
            } else {
                chargerDomaine();
            }
        }
    }

    // ---------- chargement (F1) ----------

    /** Liste les fichiers .txt du dossier et charge celui choisi ; un fichier faux affiche l'erreur. */
    private boolean chargerDomaine() {
        File[] fichiers = new File(dossierDonnees).listFiles((d, nom) -> nom.endsWith(".txt"));
        if (fichiers == null || fichiers.length == 0) {
            vue.afficherMessage("Aucun fichier .txt dans le dossier " + dossierDonnees);
            return false;
        }
        Arrays.sort(fichiers);   //ordre alphabetique, toujours le meme
        String[] noms = new String[fichiers.length];
        for (int i = 0; i < fichiers.length; i++) noms[i] = fichiers[i].getName();
        while (true) {
            int choix = vue.choisir("Choisir un domaine", noms);
            if (choix == 0) return gestion != null;   //on garde le domaine deja charge s il y en a un
            try {
                DomaineSkiable d = new LecteurFichier().lire(fichiers[choix - 1].getPath());
                gestion = new GestionDomaine(d);
                vue.afficherMessage("Domaine « " + d.getNom() + " » chargé : " + d.nbPoints() + " points, "
                        + d.getLiaisons().size() + " liaisons.");
                return true;
            } catch (DonneesInvalidesException e) {
                vue.afficherMessage("Fichier refusé : " + e.getMessage());
            }
        }
    }

    // ---------- menu usager ----------

    private void menuUsager() {
        while (true) {
            int choix = vue.choisir("Borne usager", new String[]{
                    "Voir les pistes et remontées ouvertes",
                    "Chercher l'itinéraire le plus rapide",
                    "Comparer durée et difficulté (multicritère)",
                    "Chercher une boucle de glisse"});
            if (choix == 0) return;
            if (choix == 1) vue.afficherLiaisons("Liaisons ouvertes", liaisonsOuvertes());
            if (choix == 2) itineraire();
            if (choix == 3) multicritere();
            if (choix == 4) boucle();
        }
    }

    private void itineraire() {
        Point depart = vue.choisirPoint("Point de départ :", domaine().getPoints());
        if (depart == null) return;
        Point arrivee = vue.choisirPoint("Point d'arrivée :", domaine().getPoints());
        if (arrivee == null) return;
        if (depart == arrivee) {
            vue.afficherMessage("Départ et arrivée identiques : utilisez plutôt la boucle de glisse.");
            return;
        }
        Piste.Niveau niveau = vue.choisirNiveau();
        vue.afficherItineraire(depart + " -> " + arrivee, Dijkstra.calculer(domaine(), depart, arrivee, niveau));
    }

    private void multicritere() {
        Point depart = vue.choisirPoint("Point de départ :", domaine().getPoints());
        if (depart == null) return;
        Point arrivee = vue.choisirPoint("Point d'arrivée :", domaine().getPoints());
        if (arrivee == null || arrivee == depart) return;
        ArrayList<Itineraire> liste = Multicritere.calculer(domaine(), depart, arrivee);
        if (liste.isEmpty()) vue.afficherMessage("Aucun itinéraire possible.");
        for (Itineraire it : liste) {
            vue.afficherItineraire("En restant au niveau " + it.niveauMax() + " ou moins", it);
        }
    }

    private void boucle() {
        Point depart = vue.choisirPoint("Point de départ et d'arrivée :", domaine().getPoints());
        if (depart == null) return;
        int minutes = vue.lireEntier("Durée maximale en minutes (1 à 240) : ", 1, 240);
        Piste.Niveau niveau = vue.choisirNiveau();
        Itineraire it = BoucleDeGlisse.chercher(depart, minutes * 60, niveau);
        if (it == null) {
            vue.afficherMessage("Aucune boucle ne tient en " + minutes + " min : essayez une durée plus longue.");
        } else {
            vue.afficherItineraire("Boucle de " + minutes + " min max", it);
        }
    }

    // ---------- menu gestionnaire ----------

    private void menuGestionnaire() {
        String mdp = vue.lireTexte("Mot de passe : ");
        if (!gestion.authentifier(mdp)) {
            vue.afficherMessage("Mot de passe incorrect.");
            return;
        }
        while (true) {
            int choix = vue.choisir("Espace gestionnaire", new String[]{
                    "Voir toutes les liaisons",
                    "Ouvrir ou fermer une piste / remontée",
                    "Analyser les conséquences d'une fermeture",
                    "Capacité maximale et goulots (Ford-Fulkerson)",
                    "Taux de sollicitation des remontées",
                    "Changer la capacité d'une remontée",
                    "Voir le journal des signalements"});
            if (choix == 0) return;
            if (choix == 1) vue.afficherLiaisons("Toutes les liaisons", domaine().getLiaisons());
            if (choix == 2) ouvrirFermer();
            if (choix == 3) analyserFermeture();
            if (choix == 4) capacite();
            if (choix == 5) taux();
            if (choix == 6) changerCapacite();
            if (choix == 7) vue.afficherJournal(gestion.getJournal());
        }
    }

    private void ouvrirFermer() {
        Liaison l = vue.choisirLiaison("Liaison à modifier :", domaine().getLiaisons());
        if (l == null) return;
        Etat nouvelEtat = l.estOuvert() ? Etat.FERME : Etat.OUVERT;   //on inverse l etat actuel
        String motif = vue.lireTexte("Motif (vent, damage, ...) : ");
        gestion.changerEtat(l, nouvelEtat, motif);
        vue.afficherMessage(l.getNom() + " est maintenant " + nouvelEtat + ".");
    }

    private void analyserFermeture() {
        Liaison l = vue.choisirLiaison("Liaison dont on simule la fermeture :", domaine().getLiaisons());
        if (l == null) return;
        Point ref = vue.choisirPoint("Point de référence (en général le front de neige) :", domaine().getPoints());
        if (ref == null) return;
        vue.afficherRapportFermeture(l, AnalyseFermeture.analyser(domaine(), l, ref));
    }

    private void capacite() {
        Point source = vue.choisirPoint("Départ des skieurs :", domaine().getPoints());
        if (source == null) return;
        Point puits = vue.choisirPoint("Destination :", domaine().getPoints());
        if (puits == null || puits == source) return;
        vue.afficherFlot(source, puits, FlotMaximum.calculer(domaine(), source, puits));
    }

    private void taux() {
        Point depart = vue.choisirPoint("Départ des skieurs :", domaine().getPoints());
        if (depart == null) return;
        Point arrivee = vue.choisirPoint("Destination :", domaine().getPoints());
        if (arrivee == null || arrivee == depart) return;
        int skieurs = vue.lireEntier("Demande en skieurs par heure : ", 1, 100000);
        Itineraire it = Dijkstra.calculer(domaine(), depart, arrivee, Piste.Niveau.NOIRE);
        if (it == null) {
            vue.afficherMessage("Aucun itinéraire possible.");
            return;
        }
        vue.afficherItineraire("Itinéraire suivi par les skieurs (le plus rapide)", it);
        vue.afficherTaux(it, skieurs);
    }

    private void changerCapacite() {
        ArrayList<Remontee> remontees = new ArrayList<>();
        for (Liaison l : domaine().getLiaisons()) {
            if (l instanceof Remontee) remontees.add((Remontee) l);
        }
        Remontee r = (Remontee) vue.choisirLiaison("Remontée :", remontees);
        if (r == null) return;
        vue.afficherMessage("Capacité actuelle : " + r.getCapaciteSkieursH() + " skieurs/h (doubler = x 2)");
        int capacite = vue.lireEntier("Nouvelle capacité : ", 1, 100000);
        gestion.changerCapacite(r, capacite);
        vue.afficherMessage("Capacité modifiée. Relancez l'option 4 pour comparer.");
    }

    // ---------- outils ----------

    private DomaineSkiable domaine() {
        return gestion.getDomaine();
    }

    private ArrayList<Liaison> liaisonsOuvertes() {
        ArrayList<Liaison> ouvertes = new ArrayList<>();
        for (Liaison l : domaine().getLiaisons()) {
            if (l.estOuvert()) ouvertes.add(l);
        }
        return ouvertes;
    }
}
