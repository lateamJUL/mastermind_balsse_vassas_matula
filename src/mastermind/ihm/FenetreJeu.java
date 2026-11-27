package mastermind.ihm;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import mastermind.modele.Combinaison;
import mastermind.modele.Partie;

public class FenetreJeu extends JFrame {

    private final boolean demonstration;
    private Partie partie;
    private final StringBuilder brouillon = new StringBuilder();
    private final LigneGraphique[] lignes = new LigneGraphique[Partie.MAX_ESSAIS];
    private final PionGraphique[] apercu = new PionGraphique[Combinaison.TAILLE];
    private final JButton[] boutonsCouleur = new JButton[Combinaison.COULEURS.length()];

    private JPanel zonePlateau;
    private JPanel zoneCouleurs;
    private JPanel zoneBrouillon;
    private JLabel lblEtat;
    private JLabel lblSecret;
    private JButton btnRetirer;
    private JButton btnValider;
    private JButton btnRejouer;
    private JButton btnAide;

    public FenetreJeu() {
        this(false);
    }

    public FenetreJeu(boolean demonstration) {
        this.demonstration = demonstration;
        initComponents();
        construireComposants();
        nouvellePartie();
        pack();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Mastermind");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        zonePlateau = new JPanel();
        zonePlateau.setPreferredSize(new Dimension(470, 450));
        zoneCouleurs = new JPanel();
        zoneCouleurs.setPreferredSize(new Dimension(280, 80));
        zoneBrouillon = new JPanel();
        zoneBrouillon.setPreferredSize(new Dimension(280, 40));
        lblEtat = new JLabel("Essai 1 sur 10");
        lblSecret = new JLabel("Secret : ? ? ? ?");
        btnRetirer = new JButton("Retirer le dernier");
        btnValider = new JButton("Valider");
        btnRejouer = new JButton("Rejouer");
        btnAide = new JButton("Aide");

        btnRetirer.addActionListener(e -> retirer());
        btnValider.addActionListener(e -> valider());
        btnRejouer.addActionListener(e -> nouvellePartie());
        btnAide.addActionListener(e -> afficherAide());

        JPanel commandes = new JPanel(new GridLayout(2, 2, 6, 6));
        commandes.add(btnRetirer);
        commandes.add(btnValider);
        commandes.add(btnRejouer);
        commandes.add(btnAide);

        JPanel zoneDroite = new JPanel();
        zoneDroite.setLayout(new BoxLayout(zoneDroite, BoxLayout.Y_AXIS));
        ajouterAGauche(zoneDroite, lblEtat);
        ajouterAGauche(zoneDroite, lblSecret);
        zoneDroite.add(Box.createVerticalStrut(15));
        ajouterAGauche(zoneDroite, new JLabel("Couleurs"));
        ajouterAGauche(zoneDroite, zoneCouleurs);
        zoneDroite.add(Box.createVerticalStrut(15));
        ajouterAGauche(zoneDroite, new JLabel("Proposition en préparation"));
        ajouterAGauche(zoneDroite, zoneBrouillon);
        zoneDroite.add(Box.createVerticalStrut(15));
        ajouterAGauche(zoneDroite, commandes);
        zoneDroite.add(Box.createVerticalGlue());

        JPanel contenu = new JPanel(new BorderLayout(20, 0));
        contenu.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        contenu.add(zonePlateau, BorderLayout.CENTER);
        contenu.add(zoneDroite, BorderLayout.EAST);
        setContentPane(contenu);
    }

    private void ajouterAGauche(JPanel panneau, JComponent composant) {
        composant.setAlignmentX(Component.LEFT_ALIGNMENT);
        composant.setMaximumSize(new Dimension(280, composant.getPreferredSize().height));
        panneau.add(composant);
    }

    private void construireComposants() {
        zonePlateau.setLayout(new GridLayout(lignes.length + 1, 1, 0, 3));
        JPanel entete = new JPanel(new GridLayout(1, 7, 4, 0));
        for (String titre : new String[]{"Essai", "P1", "P2", "P3", "P4", "BP", "MP"}) {
            entete.add(new JLabel(titre, SwingConstants.CENTER));
        }
        zonePlateau.add(entete);
        for (int i = 0; i < lignes.length; i++) {
            lignes[i] = new LigneGraphique(i + 1);
            zonePlateau.add(lignes[i]);
        }

        zoneBrouillon.setLayout(new GridLayout(1, 4, 3, 0));
        for (int i = 0; i < apercu.length; i++) {
            apercu[i] = new PionGraphique();
            zoneBrouillon.add(apercu[i]);
        }

        zoneCouleurs.setLayout(new GridLayout(2, 3, 3, 3));
        for (int i = 0; i < boutonsCouleur.length; i++) {
            final String code = String.valueOf(Combinaison.COULEURS.charAt(i));
            JButton bouton = new JButton(code);
            bouton.setBackground(PionGraphique.fond(code));
            bouton.setForeground(PionGraphique.encre(code));
            bouton.setOpaque(true);
            bouton.setBorderPainted(false);
            bouton.addActionListener(e -> ajouter(code));
            boutonsCouleur[i] = bouton;
            zoneCouleurs.add(bouton);
        }
    }

    private void ajouter(String code) {
        if (partie.estTerminee() || brouillon.length() >= Combinaison.TAILLE) {
            return;
        }
        brouillon.append(code);
        actualiser();
    }

    private void retirer() {
        if (partie.estTerminee() || brouillon.length() == 0) {
            return;
        }
        brouillon.deleteCharAt(brouillon.length() - 1);
        actualiser();
    }

    private void valider() {
        if (partie.proposer(brouillon.toString())) {
            brouillon.setLength(0);
        }
        actualiser();
    }

    private void nouvellePartie() {
        Combinaison secret = demonstration ? new Combinaison("RBRV") : Combinaison.tirer(new Random());
        partie = new Partie(secret);
        brouillon.setLength(0);
        actualiser();
    }

    private void afficherAide() {
        JOptionPane.showMessageDialog(this,
                "Trouvez le secret de 4 couleurs (R, B, V, J, O, M) en 10 essais au plus.\n"
                + "BP (bien placés) : bonne couleur à la bonne position.\n"
                + "MP (mal placés) : bonne couleur à une autre position.\n"
                + "Un pion du secret ne compte qu'une fois.\n\n"
                + "Exemple : secret R B R V, proposition B R R R\n"
                + "-> le R en 3e position est bien placé : 1 BP\n"
                + "-> le B et un seul des deux autres R sont mal placés : 2 MP",
                "Aide", JOptionPane.INFORMATION_MESSAGE);
    }

    private void actualiser() {
        int n = partie.getNombreEssais();
        boolean fini = partie.estTerminee();
        for (int i = 0; i < lignes.length; i++) {
            lignes[i].afficher(i < n ? partie.getEssai(i) : null);
        }
        for (int i = 0; i < apercu.length; i++) {
            String code = i < brouillon.length() ? brouillon.substring(i, i + 1) : "";
            apercu[i].afficher(code);
        }
        for (JButton bouton : boutonsCouleur) {
            bouton.setEnabled(!fini && brouillon.length() < Combinaison.TAILLE);
        }
        btnRetirer.setEnabled(!fini && brouillon.length() > 0);
        btnValider.setEnabled(!fini && brouillon.length() == Combinaison.TAILLE);
        btnRejouer.setEnabled(fini);
        lblSecret.setText("Secret : " + partie.getSecretRevele());
        if (!fini) {
            lblEtat.setText("Essai " + (n + 1) + " sur " + Partie.MAX_ESSAIS);
        } else if (Partie.GAGNEE.equals(partie.getEtat())) {
            lblEtat.setText("Victoire en " + n + " essai(s)");
        } else {
            lblEtat.setText("Perdu en " + n + " essais");
        }
    }
}
