package mastermind.console;

import java.util.Random;
import java.util.Scanner;
import mastermind.modele.Chronometre;
import mastermind.modele.Combinaison;
import mastermind.modele.Essai;
import mastermind.modele.Partie;

public class MainConsole {

    public static void main(String[] args) {
        Scanner clavier = new Scanner(System.in);
        Combinaison secret = choisirSecret(args, clavier);
        if (secret == null) {
            System.out.println("Entrée fermée, fin du programme.");
            return;
        }
        Partie partie = new Partie(secret);
        Chronometre chrono = new Chronometre();
        chrono.demarrer();
        boolean continuer = true;
        while (continuer) {
            afficherPlateau(partie);
            if (partie.estTerminee()) {
                afficherFin(partie);
                chrono.arreter();
                System.out.println("Temps : " + Chronometre.formater(chrono.getSecondes()));
                continuer = false;
            } else {
                continuer = jouerUnTour(partie, clavier);
            }
        }
    }

    static Combinaison choisirSecret(String[] args, Scanner clavier) {
        String mode = args.length > 0 ? args[0] : "";
        if ("--demo".equals(mode)) {
            return new Combinaison("RBRV");
        }
        if ("--2joueurs".equals(mode)) {
            return demanderSecret(clavier);
        }
        return Combinaison.tirer(new Random());
    }

    static Combinaison demanderSecret(Scanner clavier) {
        System.out.println("Mode 2 joueurs : le joueur 1 choisit le secret, le joueur 2 ne regarde pas.");
        while (true) {
            System.out.print("Joueur 1, entrez le secret (4 couleurs parmi R, B, V, J, O, M) : ");
            if (!clavier.hasNextLine()) {
                return null;
            }
            String saisie = clavier.nextLine();
            if (Combinaison.estValide(saisie)) {
                cacherSecret();
                return new Combinaison(Combinaison.normaliser(saisie));
            }
            System.out.println("Secret invalide, recommencez.");
        }
    }

    static void cacherSecret() {
        for (int i = 0; i < 50; i++) {
            System.out.println();
        }
        System.out.println("Secret enregistré. Joueur 2, à vous de jouer !");
    }

    static boolean jouerUnTour(Partie partie, Scanner clavier) {
        System.out.println("Couleurs : R B V J O M");
        System.out.print("Votre proposition (4 couleurs) : ");
        if (!clavier.hasNextLine()) {
            System.out.println();
            System.out.println("Entrée fermée, fin du programme.");
            return false;
        }
        String saisie = clavier.nextLine();
        if (!partie.proposer(saisie)) {
            System.out.println("Entrez quatre couleurs parmi R, B, V, J, O, M");
        }
        return true;
    }

    public static void afficherPlateau(Partie partie) {
        System.out.println();
        System.out.println("Essai   Proposition   BP   MP");
        for (int i = 0; i < Partie.MAX_ESSAIS; i++) {
            if (i < partie.getNombreEssais()) {
                afficherLigne(i + 1, partie.getEssai(i));
            } else {
                afficherLigne(i + 1, null);
            }
        }
        System.out.println("Essais utilisés : " + partie.getNombreEssais() + " / " + Partie.MAX_ESSAIS
                + "   Secret : " + partie.getSecretRevele());
    }

    static void afficherLigne(int numero, Essai essai) {
        String pions = "";
        String bp = "-";
        String mp = "-";
        for (int i = 0; i < Combinaison.TAILLE; i++) {
            if (essai == null) {
                pions = pions + ". ";
            } else {
                pions = pions + essai.getProposition().couleurA(i) + " ";
            }
        }
        if (essai != null) {
            bp = String.valueOf(essai.getResultat().getBienPlaces());
            mp = String.valueOf(essai.getResultat().getMalPlaces());
        }
        System.out.println(String.format("%5d   %-11s   %2s   %2s", numero, pions, bp, mp));
    }

    static void afficherFin(Partie partie) {
        if (partie.getEtat().equals(Partie.GAGNEE)) {
            System.out.println("Victoire en " + partie.getNombreEssais() + " essai(s) !");
        } else {
            System.out.println("Perdu : les " + Partie.MAX_ESSAIS + " essais sont épuisés.");
        }
        System.out.println("Le secret était : " + partie.getSecretRevele());
    }
}
