import controleur.Controleur;
import vue.VueConsole;

public class Main {
    public static void main(String[] args) {
        String dossier = args.length > 0 ? args[0] : "donnees";
        VueConsole vue = new VueConsole();
        Controleur controleur = new Controleur(vue, dossier);
        controleur.lancer();
    }
}
