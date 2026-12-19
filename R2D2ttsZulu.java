import java.util.Scanner;

public class R2D2ttsZulu {
    private static final double FMIN = 150.0;
    private static final double FMAX = 3000.0;
    private static final String ALPHABET = "AÀBCÇDEÉÈFGHIJKLMNOPQRSTUVWXYZaàâbcçdeéèêëfgh'" + "iîïjklmnoôöpqrstuùvwxyz0123456789.;?";
    private static final double FREQUENCY_STEP = (FMAX - FMIN) / ALPHABET.length();
    private static final String VOYELLES = "AÀEÉÈIOUYaàâeéèêëiîïoôöuùy";
    private static final String PONCTUATION = ",;:.?!";

    private static final int DUREE_VOYELLE_MS = 100;
    private static final int DUREE_CONSONNE_CHIFFRE_MS = 50;
    private static final int PAUSE_ENTRE_LETTRES_MS = 5;
    private static final int DUREE_ESPACE_MS = 50;
    private static final int DUREE_PONCTUATION_MS = 150;
    private static final int DUREE_SILENCE_FINAL_MS = 200;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Entrez le texte à convertir en audio : ");
        String texte = scanner.nextLine();
        ferme();
        double[] audio = sonDuTexte(texte);
        StdAudio.save("r2d2.wav", audio);
        StdAudio.playInBackground("r2d2.wav");
        texteAnime(texte);
        StdAudio.read("r2d2.wav");
    }

    
    private static int nbEchantillons(double dureeMs) {
        return (int) (dureeMs * StdAudio.SAMPLE_RATE / 1000);
    }

    /**
     * Traduit la chaine fournie en entrée en
     * un tableau d'échantillons représentant le signal audio
     * @param texte le texte à lire
     * @return le tableau des échantillons du signal audio
     */
    private static double[] sonDuTexte(String texte) {
        int total = nbEchantillons(DUREE_SILENCE_FINAL_MS);
        for (int i = 0; i < texte.length(); i++) {
            total += nbEchantillons(dureeSymboleMs(texte.charAt(i)));
            if (i < texte.length() - 1) {
                total += nbEchantillons(PAUSE_ENTRE_LETTRES_MS);
            }
        }
        double[] audioGlobal = new double[total];

        int indexGlobal = 0;
        for (int i = 0; i < texte.length(); i++) {
            double[] audioSymbole = sonDuSymbole(texte.charAt(i));
            for (int j = 0; j < audioSymbole.length; j++) {
                audioGlobal[indexGlobal] = audioSymbole[j];
                indexGlobal++;
            }
            if (i < texte.length() - 1) {
                indexGlobal += nbEchantillons(PAUSE_ENTRE_LETTRES_MS); // silence (tableau déjà à 0)
            }
        }
        return audioGlobal;
    }

    /**
     * Génère le signal audio associé à un symbole 'prononçable'
     * @param symbole
     * @return le tableau des échantillons du signal audio
     */
    private static double[] sonDuSymbole(char symbole) {
        double frequence = frequence(symbole);
        int dureeSymbole = dureeSymboleMs(symbole);
        if (frequence == 0.0) {
            return new double[nbEchantillons(dureeSymbole)];
        }
        return sinus(frequence, dureeSymbole);
    }

    /**
     * Calcule la durée audio du symbole en paramètre
     * @param symbole
     * @return durée en ms
     */
    private static int dureeSymboleMs(char symbole) {
        if (VOYELLES.indexOf(symbole) != -1) {
            return DUREE_VOYELLE_MS;
        } 
        
        else if (symbole == ' ') {
            return DUREE_ESPACE_MS;
        } 
        
        else if (PONCTUATION.indexOf(symbole) != -1) {
            return DUREE_PONCTUATION_MS;
        } 
        
        else {
            return DUREE_CONSONNE_CHIFFRE_MS;
        }
    }

    /**
     * Calcule la durée audio du texte en paramètre
     * @param texte
     * @return durée en ms
     */
    private static int dureeDuTexteMs(String texte) {
        int totalDuree = 0;
        for (int i = 0; i < texte.length(); i++) {
            totalDuree += dureeSymboleMs(texte.charAt(i));
            if (i < texte.length() - 1) {
                totalDuree += PAUSE_ENTRE_LETTRES_MS;
            }
        }
        return totalDuree + DUREE_SILENCE_FINAL_MS;
    }

    /**
     * Calcule la fréquence de la sinusoïde associée au symbole
     * en paramètre.
     * @param symbole
     * @return fréquence associée au symbole, 0 si pas prononçable.
     */
    private static double frequence(char symbole) {
        int index = ALPHABET.indexOf(symbole);
        if (index == -1) {
            return 0.0;
        }
        return FMIN + index * FREQUENCY_STEP;
    }

    /**
     * Génère un signal sinusoïdal pur (avec fenêtre de Hann pour éviter les clics)
     * @param frequence
     * @param dureeMs
     * @return tableau des échantillons
     */
    public static double[] sinus(double frequence, double dureeMs) {
        double amplitude = 0.8;
        double[] signal = new double[nbEchantillons(dureeMs)];
        for (int i = 0; i < signal.length; i++) {
            double hann = 0.25 * (1 - Math.cos(2 * Math.PI * i / (signal.length - 1)));
            signal[i] = amplitude * Math.sin(2 * Math.PI * frequence * i / StdAudio.SAMPLE_RATE) * hann;
        }
        return signal;
    }

    /*************************************
     * Méthodes pour l'animation de R2D2 *
     *************************************/



    private static void ferme() {
        StdDraw.picture(0.5, 0.5, "rdosferme.png", 0.8, 0.8);
    }

    private static void ouvre() {
        StdDraw.picture(0.5, 0.5, "rdosouvert.png", 0.8, 0.8);
    }

    public static void texteAnime(String texte) {
        
        int maxCaracteres = 60;
        double x = 0.00;
        double y = 0.05;
        double xmax = 0.25;
        double largeurCaractere = 0.02;
        double largeurZone = maxCaracteres * largeurCaractere - xmax;
        double hauteurDemi = 0.05;
    
        long debutTemps = System.currentTimeMillis();
        int tempsPrevu = 0;
    
        for (int i = 0; i < texte.length(); i++) {
        
            char lettre = texte.charAt(i);
    
            int dureeMS = dureeSymboleMs(lettre) + PAUSE_ENTRE_LETTRES_MS;
    
            int debut = Math.max(0, i + 1 - maxCaracteres);
            String texteAffiche = texte.substring(debut, i + 1);
            String texteDessine = texteAffiche.replace(" ", "  ");
    
            if (frequence(lettre) == 0.0) {
                ferme();
            } 
            
            else {
                ouvre();
            }
    
            StdDraw.setPenColor(StdDraw.WHITE);
            StdDraw.filledRectangle(x + largeurZone / 2, y, largeurZone / 2, hauteurDemi);
    
            StdDraw.setPenColor(StdDraw.BLACK);
            StdDraw.textLeft(x, y, texteDessine);
    
            tempsPrevu += dureeMS;
    
            while (System.currentTimeMillis() - debutTemps < tempsPrevu) {
            }
    
            StdDraw.show();
            }
    
        ferme();
        StdDraw.show();
    }

 /*************************************
  *         Méthodes décodage         *
  *************************************/

private static final double SEUIL_SILENCE = 0.001;

public static String texteDuSon(String fichier) {
    return decodage(StdAudio.read(fichier));
}

private static String decodage(double[] echantillons) {
    String texte = "";
    int fin = echantillons.length - nbEchantillons(DUREE_SILENCE_FINAL_MS);
    int pause = nbEchantillons(PAUSE_ENTRE_LETTRES_MS);
    int position = 0;

    while (position < fin) {
        if (estSilence(echantillons, position, position + nbEchantillons(DUREE_CONSONNE_CHIFFRE_MS))) {
            int suivant = position;
            while (suivant < fin && Math.abs(echantillons[suivant]) < SEUIL_SILENCE) {
                suivant++;
            }
            int longueur = suivant - position;
            if (suivant == fin) {
                longueur += pause;
            }
            texte += symbolesSilencieux(longueur);
            position = suivant;
        } else {
            char symbole = meilleurSymbole(echantillons, position);
            texte += symbole;
            position += nbEchantillons(dureeSymboleMs(symbole)) + pause;
        }
    }
    return texte;
}

private static boolean estSilence(double[] echantillons, int debut, int fin) {
    for (int i = debut; i < fin && i < echantillons.length; i++) {
        if (Math.abs(echantillons[i]) >= SEUIL_SILENCE) {
            return false;
        }
    }
    return true;
}

private static char meilleurSymbole(double[] echantillons, int debut) {
    char espace = ' ';
    double intensiteMax = 0.0;
    for (int i = 0; i < ALPHABET.length(); i++) {
        char symbole = ALPHABET.charAt(i);
        int fin = debut + nbEchantillons(dureeSymboleMs(symbole));
        if (fin <= echantillons.length) {
            double intensite = intensiteFrequence(echantillons, debut, fin, frequence(symbole));
            if (intensite > intensiteMax) {
                intensiteMax = intensite;
                espace = symbole;
            }
        }
    }
    return espace;
}

private static double intensiteFrequence(double[] echantillons, int debut, int fin, double frequence) {
    double sommeCos = 0.0;
    double sommeSin = 0.0;
    for (int i = debut; i < fin; i++) {
        double t = (i - debut) / (double) StdAudio.SAMPLE_RATE;
        double angle = 2.0 * Math.PI * frequence * t;
        sommeCos += echantillons[i] * Math.cos(angle);
        sommeSin += echantillons[i] * Math.sin(angle);
    }
    return Math.sqrt(sommeCos * sommeCos + sommeSin * sommeSin) / (fin - debut);
}

private static String symbolesSilencieux(int longueur) {
    int pause = nbEchantillons(PAUSE_ENTRE_LETTRES_MS);
    int blocEspace = nbEchantillons(DUREE_ESPACE_MS) + pause;
    int blocPonctuation = nbEchantillons(DUREE_PONCTUATION_MS) + pause;

    int nbPonctuations = 0, nbEspaces = 0, ecartMin = Integer.MAX_VALUE;
    for (int p = 0; p <= longueur / blocPonctuation + 1; p++) {
        int e = Math.max(0, Math.round((longueur - p * blocPonctuation) / (float) blocEspace));
        int ecart = Math.abs(longueur - p * blocPonctuation - e * blocEspace);
        if (ecart < ecartMin) {
            ecartMin = ecart;
            nbPonctuations = p;
            nbEspaces = e;
        }
    }
    return ",".repeat(nbPonctuations) + " ".repeat(nbEspaces);
}
}
