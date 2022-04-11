import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class filtreAntiSpam {

    private String [] dict = new String [1000];

    public static void main(String[] args) throws FileNotFoundException {
        charger_dictionnaire();
    }

    public static void charger_dictionnaire() throws FileNotFoundException {
        File dict_File = new File("dictionnaire1000en.txt");
        Scanner obj = new Scanner(dict_File);

        while (obj.hasNextLine()) {
            System.out.println(obj.nextLine());
        }
    }
}
