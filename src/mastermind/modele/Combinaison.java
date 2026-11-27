package mastermind.modele;

import java.util.Random;

public class Combinaison {

    public static final String COULEURS = "RBVJOM";
    public static final int TAILLE = 4;

    private final String code;

    public Combinaison(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public String couleurA(int position) {
        return code.substring(position, position + 1);
    }

    public static String normaliser(String saisie) {
        if (saisie == null) {
            return "";
        }
        return saisie.replace(" ", "").toUpperCase();
    }

    public static boolean estValide(String saisie) {
        String texte = normaliser(saisie);
        if (texte.length() != TAILLE) {
            return false;
        }
        for (int i = 0; i < TAILLE; i++) {
            if (COULEURS.indexOf(texte.charAt(i)) == -1) {
                return false;
            }
        }
        return true;
    }

    public static Combinaison tirer(Random hasard) {
        String code = "";
        for (int i = 0; i < TAILLE; i++) {
            int position = hasard.nextInt(COULEURS.length());
            code = code + COULEURS.charAt(position);
        }
        return new Combinaison(code);
    }

    @Override
    public String toString() {
        return code;
    }
}
