package mastermind.ihm;

import javax.swing.SwingUtilities;

public class MainGraphique {

    public static void main(String[] args) {
        boolean demo = args.length > 0 && "--demo".equals(args[0]);
        SwingUtilities.invokeLater(() -> new FenetreJeu(demo).setVisible(true));
    }
}
