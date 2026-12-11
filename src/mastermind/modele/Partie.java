package mastermind.modele;

import java.util.ArrayList;

public class Partie {

    public static final int MAX_ESSAIS = 10;
    public static final String EN_COURS = "en cours";
    public static final String GAGNEE = "gagnee";
    public static final String PERDUE = "perdue";
    public static final int MAX_INDICES = 2;

    private final Combinaison secret;
    private final ArrayList<Essai> essais;
    private String etat;
    private int indicesDonnes;
    private final boolean[] positionDonnee = new boolean[Combinaison.TAILLE];

    public Partie(Combinaison secret) {
        this.secret = secret;
        this.essais = new ArrayList<>();
        this.etat = EN_COURS;
    }

    public boolean proposer(String saisie) {
        if (estTerminee() || !Combinaison.estValide(saisie)) {
            return false;
        }
        Combinaison proposition = new Combinaison(Combinaison.normaliser(saisie));
        Resultat resultat = Evaluateur.evaluer(secret, proposition);
        essais.add(new Essai(proposition, resultat));
        mettreAJourEtat(resultat);
        return true;
    }

    private void mettreAJourEtat(Resultat dernierResultat) {
        if (dernierResultat.estGagnant()) {
            etat = GAGNEE;
        } else if (essais.size() == MAX_ESSAIS) {
            etat = PERDUE;
        }
    }

    public int getNombreEssais() {
        return essais.size();
    }

    public Essai getEssai(int i) {
        return essais.get(i);
    }

    public String getEtat() {
        return etat;
    }

    public boolean estTerminee() {
        return etat.equals(GAGNEE) || etat.equals(PERDUE);
    }
    public String donnerIndice() {
        if (estTerminee() || indicesDonnes == MAX_INDICES) {
            return null;
        }
        for (int i = 0; i < Combinaison.TAILLE; i++) {
            if (!positionDonnee[i] && !estDejaTrouvee(i)) {
                positionDonnee[i] = true;
                indicesDonnes++;
                return "Position " + (i + 1) + " : " + secret.couleurA(i);
            }
        }
        return null;
    }

    private boolean estDejaTrouvee(int position) {
        if (essais.isEmpty()) {
            return false;
        }
        Essai dernier = essais.get(essais.size() - 1);
        return dernier.getProposition().couleurA(position).equals(secret.couleurA(position));
    }

    public int getIndicesRestants() {
        return MAX_INDICES - indicesDonnes;
    }
    public String getSecretRevele() {
        if (!estTerminee()) {
            return "? ? ? ?";
        }
        return secret.getCode();
    }
}
