import java.nio.file.Path;
import java.nio.file.NoSuchFileException;
import java.nio.file.AccessDeniedException;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

public class AppBanc {

        private static RepositoriContingut rc = new RepositoriContingut();

        public static void main(String[] args) {

                FileManager fileManager = new FileManager();

                Path entrada = Path.of("Entrada");
                Path processats = entrada.resolve("Processats");

                if (fileManager.existeixCarpeta(entrada)) {

                        System.out.println("La carpeta Entrada existeix.");

                        try {

                                // Buscar els fitxers originals
                                List<Path> fitxers = fileManager.buscarFitxersExtracte(entrada);

                                if (fitxers.isEmpty()) {
                                        System.out.println("No hi ha fitxers per processar.");
                                        return;
                                }

                                // Crear la carpeta Processats
                                fileManager.crearDirectori(processats);

                                // Esborrar els fitxers de sortida anteriors
                                fileManager.esborrarFitxer(
                                                entrada.resolve("transferencies.csv"));
                                fileManager.esborrarFitxer(
                                                entrada.resolve("pagaments.csv"));
                                fileManager.esborrarFitxer(
                                                entrada.resolve("recarregues.csv"));
                                fileManager.esborrarFitxer(
                                                entrada.resolve("altres.dat"));

                                fileManager.esborrarFitxer(
                                                processats.resolve("transferencies_p.csv"));
                                fileManager.esborrarFitxer(
                                                processats.resolve("pagaments_p.csv"));
                                fileManager.esborrarFitxer(
                                                processats.resolve("recarregues_p.csv"));

                                // Crear les llistes de moviments
                                List<String> transferencies = new ArrayList<>();
                                List<String> pagaments = new ArrayList<>();
                                List<String> recarregues = new ArrayList<>();
                                List<Statements> altres = new ArrayList<>();

                                // Llegir tots els fitxers originals
                                for (Path fitxer : fitxers) {

                                        try {

                                                List<String> linies = rc.llegirFitxer(fitxer, false);

                                                System.out.println(
                                                                "Moviments llegits: " + linies.size());

                                                // Classificar cada moviment
                                                for (String linia : linies) {

                                                        String[] dades = linia.split(";", -1);

                                                        // Comprovar les 10 columnes
                                                        if (dades.length != 10) {
                                                                System.out.println(
                                                                                "Linia incorrecta: " + linia);
                                                                continue;
                                                        }

                                                        String tipus = dades[0];

                                                        // Eliminar la primera columna
                                                        String moviment = linia.substring(
                                                                        linia.indexOf(";") + 1);

                                                        if (tipus.equals("Transferir")) {

                                                                transferencies.add(moviment);

                                                        } else if (tipus.equals("Pago con tarjeta")
                                                                        || tipus.equals("Reembolso de tarjeta")) {

                                                                pagaments.add(moviment);

                                                        } else if (tipus.equals("Recargas")) {

                                                                recarregues.add(moviment);

                                                        } else {

                                                                // Crear un objecte Statements
                                                                Statements movimentAltres = new Statements(
                                                                                dades[0],
                                                                                dades[1],
                                                                                dades[2],
                                                                                dades[3],
                                                                                dades[4],
                                                                                dades[5],
                                                                                dades[6],
                                                                                dades[7],
                                                                                dades[8],
                                                                                dades[9]);

                                                                altres.add(movimentAltres);

                                                                System.out.println("Altres: " + tipus);
                                                        }
                                                }

                                        } catch (NoSuchFileException e) {

                                                System.out.println(
                                                                "El fitxer no existeix: " + e.getFile());

                                        } catch (AccessDeniedException e) {

                                                System.out.println(
                                                                "Acces denegat: " + e.getFile());

                                        } catch (IOException e) {

                                                System.out.println(
                                                                "Error llegint el fitxer: " + e.getMessage());
                                        }
                                }

                                // PART 1: Crear els fitxers CSV

                                String capcalera = "Producte;Data inici;Data fi;Descripció;Import;Comissió;Divisa;Estat;Saldo";

                                if (!transferencies.isEmpty()) {
                                        transferencies.add(0, capcalera);
                                }

                                if (!pagaments.isEmpty()) {
                                        pagaments.add(0, capcalera);
                                }

                                if (!recarregues.isEmpty()) {
                                        recarregues.add(0, capcalera);
                                }

                                Path fitxerTR = entrada.resolve("transferencies.csv");
                                Path fitxerPG = entrada.resolve("pagaments.csv");
                                Path fitxerRE = entrada.resolve("recarregues.csv");

                                rc.escriureFitxer(fitxerTR, transferencies);
                                rc.escriureFitxer(fitxerPG, pagaments);
                                rc.escriureFitxer(fitxerRE, recarregues);

                                System.out.println("Fitxers CSV creats correctament!");

                                // PART 2: Crear els fitxers processats

                                Path destiTR = processats.resolve(
                                                fitxerTR.resolveSibling(
                                                                "transferencies_p.csv").getFileName());

                                Path destiPG = processats.resolve(
                                                fitxerPG.resolveSibling(
                                                                "pagaments_p.csv").getFileName());

                                Path destiRE = processats.resolve(
                                                fitxerRE.resolveSibling(
                                                                "recarregues_p.csv").getFileName());

                                // Copiar els fitxers
                                fileManager.copiarFitxer(fitxerTR, destiTR);
                                fileManager.copiarFitxer(fitxerPG, destiPG);
                                fileManager.copiarFitxer(fitxerRE, destiRE);

                                // Llegir els fitxers amb capcalera
                                List<String> liniesTR = rc.llegirFitxer(fitxerTR, true);

                                List<String> liniesPG = rc.llegirFitxer(fitxerPG, true);

                                List<String> liniesRE = rc.llegirFitxer(fitxerRE, true);

                                // Afegir els identificadors
                                List<String> resultatTR = afegirIds(liniesTR, "TR");

                                List<String> resultatPG = afegirIds(liniesPG, "PG");

                                List<String> resultatRE = afegirIds(liniesRE, "RE");

                                // Escriure els fitxers amb identificadors
                                rc.escriureFitxer(destiTR, resultatTR);
                                rc.escriureFitxer(destiPG, resultatPG);
                                rc.escriureFitxer(destiRE, resultatRE);

                                System.out.println(
                                                "Fitxers processats creats correctament!");

                                // PART 3: Serialitzar els altres moviments

                                Path fitxerAltres = entrada.resolve("altres.dat");

                                rc.escriureSerialitzat(fitxerAltres, altres);

                                System.out.println(
                                                "Fitxer altres.dat creat correctament!");

                                // Comprovar la deserialitzacio
                                try {

                                        List<Statements> movimentsRecuperats = rc.llegirSerialitzat(fitxerAltres);

                                        System.out.println(
                                                        "Moviments recuperats: "
                                                                        + movimentsRecuperats.size());

                                        for (Statements moviment : movimentsRecuperats) {
                                                System.out.println(moviment);
                                        }

                                } catch (ClassNotFoundException e) {

                                        System.out.println(
                                                        "Error de deserialitzacio: "
                                                                        + e.getMessage());
                                }

                        } catch (AccessDeniedException e) {

                                System.out.println(
                                                "Acces denegat: " + e.getFile());

                        } catch (IOException e) {

                                System.out.println(
                                                "Error: " + e.getMessage());
                        }

                } else {

                        System.out.println("La carpeta Entrada no existeix.");
                }
        }

        // Afegir identificadors als moviments

        public static List<String> afegirIds(List<String> linies, String prefix) {

                List<String> resultat = new ArrayList<>();

                // Si el fitxer esta buit, retornar una llista buida
                if (linies.isEmpty()) {
                        return resultat;
                }

                // Afegir la capcalera amb Id
                resultat.add("Id;" + linies.get(0));

                int comptador = 1;

                // Comencem a 1 per saltar la capcalera
                for (int i = 1; i < linies.size(); i++) {

                        String id = String.format("%s%05d", prefix, comptador);

                        resultat.add(id + ";" + linies.get(i));

                        comptador++;
                }

                return resultat;
        }

}
