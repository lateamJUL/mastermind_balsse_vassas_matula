package mastermind.modele;

public class Evaluateur {

    public static Resultat evaluer(Combinaison secret, Combinaison proposition) {
        int bienPlaces = 0;
        int malPlaces = 0;
        int[] resteSecret = new int[Combinaison.COULEURS.length()];
        int[] resteProposition = new int[Combinaison.COULEURS.length()];

        for (int i = 0; i < Combinaison.TAILLE; i++) {
            String couleurSecret = secret.couleurA(i);
            String couleurProposee = proposition.couleurA(i);
            if (couleurSecret.equals(couleurProposee)) {
                bienPlaces++;
            } else {
                resteSecret[Combinaison.COULEURS.indexOf(couleurSecret)]++;
                resteProposition[Combinaison.COULEURS.indexOf(couleurProposee)]++;
            }
        }

        for (int c = 0; c < Combinaison.COULEURS.length(); c++) {
            malPlaces = malPlaces + Math.min(resteSecret[c], resteProposition[c]);
        }

        return new Resultat(bienPlaces, malPlaces);
    }
}
