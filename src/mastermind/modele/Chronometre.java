package mastermind.modele;

public class Chronometre {

    private long debut;
    private long fin;
    private boolean enMarche;

    public void demarrer() {
        debut = System.currentTimeMillis();
        enMarche = true;
    }

    public void arreter() {
        if (enMarche) {
            fin = System.currentTimeMillis();
            enMarche = false;
        }
    }

    public int getSecondes() {
        long arret = enMarche ? System.currentTimeMillis() : fin;
        return (int) ((arret - debut) / 1000);
    }

    public static String formater(int secondes) {
        return String.format("%02d:%02d", secondes / 60, secondes % 60);
    }
}
