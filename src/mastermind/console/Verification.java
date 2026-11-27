package mastermind.console;

import java.util.ArrayList;
import java.util.Random;
import mastermind.modele.Combinaison;
import mastermind.modele.Essai;
import mastermind.modele.Evaluateur;
import mastermind.modele.Partie;
import mastermind.modele.Resultat;

public class Verification {

    private static int reussis = 0;
    private static int echoues = 0;

    public static void main(String[] args) {
        testerJalon1();
        testerJalon2();
        testerJalon3();
        testerJalon4();
        System.out.println();
        System.out.println("Bilan : " + reussis + " tests réussis, " + echoues + " échoués.");
    }

    static void verifier(String nom, String obtenu, String attendu) {
        if (obtenu.equals(attendu)) {
            reussis++;
            System.out.println("[OK]     " + nom + " : " + obtenu);
        } else {
            echoues++;
            System.out.println("[ERREUR] " + nom + " : obtenu " + obtenu + ", attendu " + attendu);
        }
    }

    static void testerJalon1() {
        System.out.println("=== Jalon 1 : Combinaison ===");
        String c = Combinaison.COULEURS;
        verifier("Couleurs repérées", c.charAt(0) + ", " + c.charAt(5) + ", " + c.indexOf("B") + ", "
                + c.indexOf("M") + ", " + c.indexOf("X"), "R, M, 1, 5, -1");
        String[] saisies = {"r b r v", "RRRR", "RBR", "RBRVX", "R ?RV", ""};
        String validites = "";
        for (String saisie : saisies) {
            validites = validites + Combinaison.estValide(saisie) + " ";
        }
        verifier("Saisies valides", validites.trim(), "true true false false false false");
        Combinaison lue = new Combinaison(Combinaison.normaliser("r b r v"));
        verifier("Positions", lue.couleurA(0) + lue.couleurA(1) + lue.couleurA(2) + lue.couleurA(3), "RBRV");
        Combinaison premier = Combinaison.tirer(new Random(12));
        Combinaison second = Combinaison.tirer(new Random(12));
        verifier("Tirage reproductible", premier.getCode().equals(second.getCode()) + " / "
                + Combinaison.estValide(premier.getCode()), "true / true");
    }

    static void testerJalon2() {
        System.out.println("=== Jalon 2 : Evaluateur ===");
        String[][] cas = {
            {"RBRV", "RBRV", "4,0"}, {"RBRV", "JJOO", "0,0"}, {"RBRV", "RRRR", "2,0"},
            {"RBRV", "BRRR", "1,2"}, {"RBRV", "BRVR", "0,4"}, {"RBVJ", "BBOO", "1,0"},
            {"RRBB", "BBRR", "0,4"}, {"RRRR", "RBBB", "1,0"}, {"RBVJ", "RBVM", "3,0"},
            {"RBVJ", "OBOO", "1,0"}
        };
        for (String[] ligne : cas) {
            verifier(ligne[0] + " / " + ligne[1], evaluer(ligne[0], ligne[1]), ligne[2]);
        }
        verifier("Appels enchaînés", evaluer("RBRV", "BRRR") + " " + evaluer("RBRV", "JJOO") + " "
                + evaluer("RBRV", "BRRR"), "1,2 0,0 1,2");
    }

    static String evaluer(String secret, String proposition) {
        Resultat r = Evaluateur.evaluer(new Combinaison(secret), new Combinaison(proposition));
        return r.getBienPlaces() + "," + r.getMalPlaces();
    }

    static void testerJalon3() {
        System.out.println("=== Jalon 3 : Essais ===");
        Combinaison secret = new Combinaison("RBRV");
        ArrayList<Essai> essais = new ArrayList<>();
        for (String code : new String[]{"JJOO", "RRRR", "BRRR"}) {
            Combinaison proposition = new Combinaison(code);
            essais.add(new Essai(proposition, Evaluateur.evaluer(secret, proposition)));
        }
        Essai deuxieme = essais.get(1);
        verifier("Deuxième ligne", deuxieme.getProposition().getCode() + " / "
                + deuxieme.getResultat().getBienPlaces() + " / " + deuxieme.getResultat().getMalPlaces(),
                "RRRR / 2 / 0");
        for (int i = 0; i < Partie.MAX_ESSAIS; i++) {
            MainConsole.afficherLigne(i + 1, i < essais.size() ? essais.get(i) : null);
        }
    }

    static void testerJalon4() {
        System.out.println("=== Jalon 4 : Partie ===");
        Partie partie = new Partie(new Combinaison("RBRV"));
        verifier("Secret caché", partie.getSecretRevele(), "? ? ? ?");
        verifier("Saisie XYZ", partie.proposer("XYZ") + " / " + partie.getNombreEssais(), "false / 0");
        verifier("Saisie b r r r", partie.proposer("b r r r") + " / " + partie.getNombreEssais(), "true / 1");
        verifier("Première ligne", partie.getEssai(0).getProposition().getCode() + " / "
                + partie.getEssai(0).getResultat(), "BRRR / 1 BP / 2 MP");

        Partie victoire = jouer(9, "RBRV");
        verifier("Victoire au 10e essai", victoire.getEtat() + " / " + victoire.getNombreEssais() + " / "
                + victoire.getSecretRevele(), "gagnee / 10 / RBRV");
        verifier("Essai après la fin", victoire.proposer("JJOO") + " / " + victoire.getNombreEssais(), "false / 10");

        Partie defaite = jouer(10, null);
        verifier("Défaite", defaite.getEtat() + " / " + defaite.getNombreEssais() + " / "
                + defaite.getSecretRevele(), "perdue / 10 / RBRV");
        verifier("Lignes 1 et 10", defaite.getEssai(0).getProposition().getCode() + " "
                + defaite.getEssai(9).getProposition().getCode(), "JJOO JJOO");
    }

    static Partie jouer(int nombreDeJJOO, String derniereProposition) {
        Partie partie = new Partie(new Combinaison("RBRV"));
        for (int i = 0; i < nombreDeJJOO; i++) {
            partie.proposer("JJOO");
        }
        if (derniereProposition != null) {
            partie.proposer(derniereProposition);
        }
        return partie;
    }
}
