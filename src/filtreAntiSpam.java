import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;

public class filtreAntiSpam {

    public static void main(String[] args) throws FileNotFoundException {
        String[] dict = new String[1000];
        int[] occ_ham = new int[1000];
        int[] occ_spam = new int[1000];
        int m_ham = 200;
        int m_spam = 200;
        String ham_file_path = "baseapp/ham/";
        String spam_file_path = "baseapp/spam/";

        charger_dictionnaire(dict);

        for(int i=0; i<m_ham; i++) {
            lire_message(ham_file_path + i +".txt", dict, occ_ham);
        }
        for(int i=0; i<m_ham; i++) {
            lire_message(spam_file_path + i +".txt", dict, occ_spam);
        }

        System.out.println("Apprentissage fini");
    }

    public static void charger_dictionnaire(String[] _dict) throws FileNotFoundException {
        File dict_File = new File("dictionnaire1000en.txt");
        Scanner obj = new Scanner(dict_File);
        int iterator = 0;
        while (obj.hasNextLine()) {
            _dict[iterator] = obj.nextLine();
            iterator += 1;
        }
    }

    public static void lire_message(String FilePath, String[] dict, int[] occ) throws FileNotFoundException {
        File file = new File(FilePath);
        Scanner message = new Scanner(file);
        String[] result;
        int indexOfElement;
        while (message.hasNextLine()) {
            result = message.nextLine().split(" ");
            /** Pour chaque ligne on récupère chaque mot **/
            for(int i=0; i<result.length; i++) {
                /** On vérifie pour chaque mot si il est dans le dictionnaire **/
                if (Arrays.asList(dict).contains(result[i].toUpperCase())) {
                    /** Si il est dans le dictionnaire, on récupère son index et on ajoute un à son tableau d'occ **/
                    indexOfElement = Arrays.asList(dict).indexOf(result[i].toUpperCase());
                    occ[indexOfElement] += 1;
                }
            }
        }
    }
}
