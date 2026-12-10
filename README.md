# SnowRide

Gestion d'un domaine skiable avec des graphes (projet Théorie des graphes, ECE ING2).

## Compiler et lancer (depuis ce dossier)

    javac -encoding UTF-8 -d out src/*.java src/*/*.java src/*/*/*.java
    java -cp out Main donnees

Mot de passe gestionnaire : `snowride`

## Packages (MVC)

| Package | Rôle |
|---|---|
| `modele.domaine` | Le graphe : `Point` (sommet), `Liaison` / `Piste` / `Remontee` (arcs), `DomaineSkiable` |
| `modele.recherche` | Les algorithmes : `Dijkstra`, `Atteignabilite` (BFS + DFS), `AnalyseFermeture`, `BoucleDeGlisse` (DFS borné), `Multicritere` (F9), `FlotMaximum` (Ford-Fulkerson), `Saturation` |
| `modele.gestion` | `GestionDomaine` : ouvrir / fermer, changer une capacité, journal |
| `donnees` | `LecteurFichier` : lit un fichier de domaine, `DonneesInvalidesException` |
| `vue` | `VueConsole` : affichage et saisies |
| `controleur` | `Controleur` : menus usager et gestionnaire |

## Algorithmes

| Fonctionnalité | Algorithme | Structure | Complexité |
|---|---|---|---|
| Itinéraire le plus rapide | Dijkstra (chap. 5) | tableaux dist / predLiaison / visite | O(n² + m) |
| Conséquences d'une fermeture | BFS (aller) + DFS (retour), avant et après | LinkedList : file (addLast) / pile (addFirst) | O(n + m) |
| Boucle de glisse | DFS borné récursif, retour arrière | ArrayList du chemin en cours | exponentiel, borné par la durée |
| Multicritère (extension) | Dijkstra lancé 4 fois | — | 4 × Dijkstra |
| Capacité, goulots | Ford-Fulkerson, chemins par BFS (chap. 7) | matrice n × n des capacités restantes | O(n · m²) |

## Données

`donnees/` : domaines chargeables (`exemple_rendu2.txt`, `val_cimes.txt`).
`donnees/erreurs/` : un défaut par fichier, pour tester le chargement.
