import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    // Crear una carpeta
    public void crearDirectori(Path directori) throws IOException {
        Files.createDirectories(directori);
    }

    // Comprovar si existeix una ruta
    public boolean existeix(Path ruta) {
        return Files.exists(ruta);
    }

    // Comprovar si una ruta es una carpeta
    public boolean existeixCarpeta(Path ruta) {
        return Files.isDirectory(ruta);
    }

    // Esborrar un fitxer si existeix
    public void esborrarFitxer(Path fitxer) throws IOException {
        Files.deleteIfExists(fitxer);
    }

    // Buscar els fitxers originals del banc
    public List<Path> buscarFitxersExtracte(Path directori)
            throws IOException {

        List<Path> fitxers = new ArrayList<>();

        try (DirectoryStream<Path> contingut = Files.newDirectoryStream(directori)) {

            for (Path fitxer : contingut) {

                String nom = fitxer.getFileName().toString();

                if (nom.matches("acc_statement_[0-9]{4}\\.csv")
                        && Files.isRegularFile(fitxer)) {

                    fitxers.add(fitxer);

                    System.out.println("Fitxer trobat: " + nom);
                }
            }
        }

        return fitxers;
    }

    // Copiar un fitxer
    public void copiarFitxer(Path origen, Path desti)
            throws IOException {

        Files.copy(origen, desti);
    }
}
