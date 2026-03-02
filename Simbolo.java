// Clase para representar un símbolo en la Tabla de Símbolos
public class Simbolo {
    String lexema;
    String tipoToken;
    String tipoDato;      // Se llena en la fase semántica
    int linea;
    boolean esReservada;

    public Simbolo(String lexema, String tipoToken, int linea) {
        this.lexema = lexema;
        this.tipoToken = tipoToken;
        this.linea = linea;
        this.tipoDato = "Desconocido";
        this.esReservada = false;
    }

    public Simbolo(String lexema, String tipoToken, int linea, boolean esReservada) {
        this.lexema = lexema;
        this.tipoToken = tipoToken;
        this.linea = linea;
        this.tipoDato = "Palabra Reservada";
        this.esReservada = esReservada;
    }

    @Override
    public String toString() {
        return String.format("Lexema: %-15s | Tipo Token: %-12s | Tipo Dato: %-15s | Línea: %d | Reservada: %s",
                lexema, tipoToken, tipoDato, linea, esReservada);
    }

    // Getters
    public String getLexema() { return lexema; }
    public String getTipoToken() { return tipoToken; }
    public String getTipoDato() { return tipoDato; }
    public int getLinea() { return linea; }
    public boolean esReservada() { return esReservada; }
}
