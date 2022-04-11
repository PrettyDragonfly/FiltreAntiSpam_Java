import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class filtreAntiSpam {

    public static void main(String[] args) throws FileNotFoundException {
        String[] dict = new String[1000];

        charger_dictionnaire(dict);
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
}
