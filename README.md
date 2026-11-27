# mastermind_balsse_vassas_matula

Mini-projet CPO (EPF) : jeu de Mastermind en Java, en console et avec une interface graphique Swing.

## Groupe

| Rôle | Membre | Identifiant GitHub |
|---|---|---|
| A (propriétaire du dépôt) | Martin Balsse | lateamJUL |
| B | Ethan Vassas | ethan0102030405060708090 |
| C | Mathieu Matula | mathieumatula |

## Environnement

- Apache NetBeans, projet Java with Ant
- JDK 26 (niveau de source du projet)

## Lancer le jeu

- **Interface graphique** : bouton Run du projet (classe principale `mastermind.ihm.MainGraphique`).
- **Console** : clic droit sur `mastermind.console.MainConsole`, puis Run File.
- **Mode démonstration** (secret fixe RBRV) : ajouter l'argument `--demo` dans Project Properties > Run > Arguments.
- **Tests des jalons 1 à 4** : clic droit sur `mastermind.console.Verification`, puis Run File.

## Règles

Le secret contient 4 pions parmi 6 couleurs (R, B, V, J, O, M), répétitions autorisées. Le joueur a 10 essais.
Après chaque proposition, le jeu indique les bien placés (BP) et les mal placés (MP).

## Organisation du code

- `mastermind.modele` : `Combinaison`, `Resultat`, `Evaluateur`, `Essai`, `Partie`
- `mastermind.console` : `MainConsole`, `Verification`
- `mastermind.ihm` : `FenetreJeu`, `LigneGraphique`, `PionGraphique`, `MainGraphique`

## Répartition des tâches

À compléter par chaque membre au fil des séances.
