import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.Scanner;

public class filtreAntiSpam {

    public static void main(String[] args) throws FileNotFoundException {
        String[] dict = new String[1000];
        int[] occ_ham = new int[1000];
        int[] occ_spam = new int[1000];
        String ham_file_path = "baseapp/ham/";
        String spam_file_path = "baseapp/spam/";

        Scanner sc = new Scanner(System.in);
        System.out.println("Combien de HAM dans la base d'apprentissage ? ");
        int m_ham = sc.nextInt();
        System.out.println("Combien de SPAM dans la base d'apprentissage ? ");
        int m_spam = sc.nextInt();

        System.out.println("Combien de HAM dans la base de test ? ");
        int m_test_ham = sc.nextInt();
        System.out.println("Combien de SPAM dans la base de test ? ");
        int m_test_spam = sc.nextInt();

        charger_dictionnaire(dict);

        /**for(int i=0; i<m_ham; i++) {
            lire_message(ham_file_path + i +".txt", dict, occ_ham);
        }
        for(int i=0; i<m_spam; i++) {
            lire_message(spam_file_path + i +".txt", dict, occ_spam);
        }**/

        double[][] result;
        /**
         * result[0] : prob_ham
         * result[1] : prob_spam
         * result[2] : occ_ham
         * result[3] : occ_spam
         */
        result = apprentissage(dict, m_ham, m_spam);

        /** Affichage des résultat de l'apprentissage **/

        /**
        System.out.println("Affichage des probabilités pour les HAM");
        for (int i=0; i<m_ham; i++){
            System.out.println(result[0][i]*100+"%");
        }

        System.out.println("Affichage des probabilités pour les SPAM");
        for (int i=0; i<m_spam; i++){
            System.out.println(result[1][i]*100+"%");
        }
        **/

        System.out.println("Apprentissage fini");

        /** TEST **/
        System.out.println("TESTS");
        for (int i = 0; i<m_test_ham; i++) {
            test(ham_file_path + i +".txt", dict, result[2], result[3], false, 1/m_test_ham);
        }
    }

    /**
     *
     * @param _dict : dictionnaire des mots connus
     * @throws FileNotFoundException
     */
    public static void charger_dictionnaire(String[] _dict) throws FileNotFoundException {
        File dict_File = new File("dictionnaire1000en.txt");
        Scanner obj = new Scanner(dict_File);
        int iterator = 0;
        while (obj.hasNextLine()) {
            String temp = obj.nextLine();
            /** Exclusion des mots de moins de 3 lettres **/
            if (temp.length()>=3) {
                _dict[iterator] = temp;
                iterator += 1;
            }
        }
    }

    /**
     *
     * @param FilePath : chemin du fichier à lire
     * @param dict : dictionnaire des mots connus
     * @throws FileNotFoundException
     * @return occ : vecteur binaire représentant le message
     */
    public static int[] lire_message(String FilePath, String[] dict) throws FileNotFoundException {
        File file = new File(FilePath);
        Scanner message = new Scanner(file);
        String[] result;
        int[] occ = new int[1000];
        int indexOfElement;
        while (message.hasNextLine()) {
            result = message.nextLine().split(" ");
            /** Pour chaque ligne on récupère chaque mot **/
            for(int i=0; i<result.length; i++) {
                /** On vérifie pour chaque mot si il est dans le dictionnaire **/
                if (Arrays.asList(dict).contains(result[i].toUpperCase())) {
                    /** Si il est dans le dictionnaire, on récupère son index et on ajoute un à son tableau d'occ **/
                    indexOfElement = Arrays.asList(dict).indexOf(result[i].toUpperCase());
                    occ[indexOfElement] = 1;
                }
            }
        }
        return occ;
    }

    public static void recupere_occurences(String FilePath, String[] dict, double[] occ) throws FileNotFoundException {
        File file = new File(FilePath);
        Scanner message = new Scanner(file);
        String[] result;
        int indexOfElement;

        /** Empêcher un fichier de compter pour plusieurs dans les occurences **/
        boolean[] rencontre = new boolean[1000];
        for (int i=0; i<1000; i++) {
            rencontre[i] = false;
        }

        while (message.hasNextLine()) {
            result = message.nextLine().split(" ");
            /** Pour chaque ligne on récupère chaque mot **/
            for(int i=0; i<result.length; i++) {
                /** On vérifie pour chaque mot si il est dans le dictionnaire **/
                if (Arrays.asList(dict).contains(result[i].toUpperCase())) {
                    /** Si il est dans le dictionnaire, on récupère son index et on ajoute un à son tableau d'occ **/
                    indexOfElement = Arrays.asList(dict).indexOf(result[i].toUpperCase());
                    /** Il faut empêcher un même fichier d'écrire plusieurs fois ici **/
                    if (!rencontre[indexOfElement]) {
                        occ[indexOfElement] += 1;
                        rencontre[indexOfElement] = true;
                    }
                }
            }
        }
    }

    /**
     * Récupère les bj_spam et bj_ham pour chaque mot j du dictionnaire
     */
    public static double[][] apprentissage(String[] dict, int nb_ham, int nb_spam) throws FileNotFoundException {
        System.out.println("Apprentissage en cours");

        //Tableau pour savoir combien de ham contiennent chaque mot j
        double[] occ_ham = new double[1000];

        //Tableau pour savoir combien de spam contiennent chaque mot j
        double[] occ_spam = new double[1000];

        /** Base de HAM **/
        for (int i = 0; i<nb_ham; i++) {
            recupere_occurences("baseapp/ham/" + i +".txt", dict, occ_ham);
        }

        /** Base de SPAM **/
        for (int i = 0; i<nb_ham; i++) {
            recupere_occurences("baseapp/spam/" + i +".txt", dict, occ_spam);
        }

        /** CALCUL DES PROBABILITÉS PAR LES FRÉQUENCES **/
        //Tableaux pour stocker les probas pour chaque mot j du dictionnaire
        double[] prob_ham = new double[1000];
        double[] prob_spam = new double[1000];

        for(int i = 0; i<nb_ham; i++) {
            prob_ham[i] = (occ_ham[i]+1)/(nb_ham+2);
        }

        for(int i = 0; i<nb_spam; i++) {
            prob_spam[i] = (occ_spam[i]+1)/(nb_spam+2);
        }
        /***********************************************/

        /** CALCUL DES PROBABILITÉS À PRIORI **/
        double PY_spam = (double)nb_spam/(double)(nb_spam+nb_ham);
        double PY_ham = 1-PY_spam;

        System.out.println("Probabilités à priori :");
        System.out.println("P(Y=SPAM) = "+PY_spam);
        System.out.println("P(Y=HAM) = "+PY_ham);
        /*************************************/

        double[][] result = new double [4][1000];
        result[0] = prob_ham;
        result[1] = prob_spam;
        result[2] = occ_ham;
        result[3] = occ_spam;
        return result;
    }

    /**
     * Étiquète un fichier spam ou ham
     * @param FilePath : chemin du fichier à étiquetter
     * @param dict : dictionnaire des mots connus
     * @param ham_occ : tableau d'occurences des mots connus dans des mails de type ham
     * @param spam_occ : tableau d'occurences des mots connus dans des mails de type spam
     * @param spam : le fichier est un mail de catégorie spam ou non (ham)
     * @param P_Xx : probabilité P(X=x)
     * @throws FileNotFoundException
     */
    public static void test(String FilePath, String[] dict, double[] ham_occ, double[] spam_occ, boolean spam, double P_Xx) throws FileNotFoundException {
        File file = new File(FilePath);
        Scanner message_test = new Scanner(file);

        /** On lit le message et on récupère le vecteur binaire qui le représente **/
        int[] occ = new int[1000];
        occ = lire_message(FilePath, dict);

        double PY_spam_x = 0;
        double PY_ham_x = 0;


    }
}
