import java.io.Serializable;

public class Statements implements Serializable {

    private static final long serialVersionUID = 1L;

    private String tipusMoviment;
    private String producte;
    private String dataInici;
    private String dataFi;
    private String descripcio;
    private String importMoviment;
    private String comissio;
    private String divisa;
    private String estat;
    private String saldo;

    // Constructor
    public Statements(String tipusMoviment, String producte,
            String dataInici, String dataFi, String descripcio,
            String importMoviment, String comissio, String divisa,
            String estat, String saldo) {

        this.tipusMoviment = tipusMoviment;
        this.producte = producte;
        this.dataInici = dataInici;
        this.dataFi = dataFi;
        this.descripcio = descripcio;
        this.importMoviment = importMoviment;
        this.comissio = comissio;
        this.divisa = divisa;
        this.estat = estat;
        this.saldo = saldo;
    }

    @Override
    public String toString() {
        return tipusMoviment + ";" + producte + ";" +
                dataInici + ";" + dataFi + ";" +
                descripcio + ";" + importMoviment + ";" +
                comissio + ";" + divisa + ";" +
                estat + ";" + saldo;
    }
}
