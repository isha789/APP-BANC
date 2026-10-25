import java.io.ObjectInputStream;
import java.util.ArrayList;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

public class RepositoriContingut {

    // Llegir les linies d'un fitxer
    public List<String> llegirFitxer(Path fitxer, boolean isHeader)
            throws IOException {

        List<String> contingut = new ArrayList<>();

        try (BufferedReader br = Files.newBufferedReader(
                fitxer, StandardCharsets.UTF_8)) {

            String linia;

            // Saltar la capcalera si no la volem
            if (!isHeader) {
                br.readLine();
            }

            while ((linia = br.readLine()) != null) {
                contingut.add(linia);
            }
        }

        return contingut;
    }

    // Escriure una llista de linies en un fitxer
    public void escriureFitxer(Path fitxer, List<String> contingut)
            throws IOException {

        try (BufferedWriter bw = Files.newBufferedWriter(
                fitxer, StandardCharsets.UTF_8)) {

            for (String linia : contingut) {
                bw.write(linia);
                bw.newLine();
            }
        }
    }

    // Afegir una linia al final del fitxer
    public void afegirLinia(Path fitxer, String linia)
            throws IOException {

        try (BufferedWriter bw = Files.newBufferedWriter(
                fitxer,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {

            bw.write(linia);
            bw.newLine();
        }
    }

    // Guardar moviments en un fitxer serialitzat
    public void escriureSerialitzat(Path fitxer, List<Statements> moviments)
            throws IOException {

        try (ObjectOutputStream oos = new ObjectOutputStream(
                Files.newOutputStream(fitxer))) {

            oos.writeObject(moviments);
        }
    }

    @SuppressWarnings("unchecked")
    public List<Statements> llegirSerialitzat(Path fitxer)
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream ois = new ObjectInputStream(
                Files.newInputStream(fitxer))) {

            List<Statements> moviments = (List<Statements>) ois.readObject();

            return moviments;
        }
    }

}
