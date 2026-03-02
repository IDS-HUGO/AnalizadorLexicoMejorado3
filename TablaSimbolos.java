import java.util.HashMap;
import java.util.LinkedHashMap;

// Clase para gestionar la Tabla de Símbolos
public class TablaSimbolos {
    private LinkedHashMap<String, Simbolo> tabla;

    public TablaSimbolos() {
        // Usar LinkedHashMap para mantener el orden de inserción
        this.tabla = new LinkedHashMap<>();
        // Pre-cargar palabras reservadas del lenguaje
        instalarPalabrasReservadas();
    }

    // Instala todas las palabras reservadas comunes
    private void instalarPalabrasReservadas() {
        String[] palabrasReservadas = {
            "if", "else", "while", "for", "do", "switch", "case", "default",
            "break", "continue", "return", "void", "int", "float", "double",
            "char", "boolean", "string", "long", "short", "byte", "public",
            "private", "protected", "static", "final", "class", "interface",
            "extends", "implements", "new", "this", "super", "true", "false",
            "null", "try", "catch", "finally", "throw", "throws", "import",
            "package", "abstract", "synchronized", "volatile"
        };

        for (String palabra : palabrasReservadas) {
            tabla.put(palabra, new Simbolo(palabra, "KEYWORD", 0, true));
        }
    }

    /**
     * Inserta un nuevo símbolo o retorna el existente
     * @param lexema El nombre del símbolo
     * @param tipoToken El tipo de token (ID, NUM, DECIMAL)
     * @param linea El número de línea donde se encontró
     * @return El objeto Simbolo insertado o existente
     */
    public Simbolo insertarOBuscar(String lexema, String tipoToken, int linea) {
        if (tabla.containsKey(lexema)) {
            // Si ya existe, retorna el símbolo existente (puede ser una palabra reservada)
            return tabla.get(lexema);
        }

        // Es un nuevo identificador, número o decimal
        Simbolo nuevo = new Simbolo(lexema, tipoToken, linea);
        tabla.put(lexema, nuevo);
        return nuevo;
    }

    /**
     * Busca un símbolo por su lexema
     */
    public Simbolo buscar(String lexema) {
        return tabla.get(lexema);
    }

    /**
     * Retorna la cantidad de símbolos en la tabla
     */
    public int getTamanio() {
        return tabla.size();
    }

    /**
     * Retorna la cantidad de palabras reservadas
     */
    public long contarPalabrasReservadas() {
        return tabla.values().stream().filter(Simbolo::esReservada).count();
    }

    /**
     * Retorna la cantidad de identificadores
     */
    public long contarIdentificadores() {
        return tabla.values().stream()
                .filter(s -> s.getTipoToken().equals("ID")).count();
    }

    /**
     * Retorna la cantidad de números
     */
    public long contarNumeros() {
        return tabla.values().stream()
                .filter(s -> s.getTipoToken().equals("NUM")).count();
    }

    /**
     * Retorna la cantidad de decimales
     */
    public long contarDecimales() {
        return tabla.values().stream()
                .filter(s -> s.getTipoToken().equals("DECIMAL")).count();
    }

    /**
     * Muestra el contenido completo de la tabla de símbolos
     */
    public void mostrarTabla() {
        System.out.println("\n" + "=".repeat(100));
        System.out.println("TABLA DE SÍMBOLOS - CONTENIDO COMPLETO");
        System.out.println("=".repeat(100));
        
        if (tabla.isEmpty()) {
            System.out.println("La tabla está vacía.");
            return;
        }

        System.out.println(String.format("%-15s | %-12s | %-15s | %-6s | %s",
                "Lexema", "Tipo Token", "Tipo Dato", "Línea", "Reservada"));
        System.out.println("-".repeat(100));

        for (Simbolo simbolo : tabla.values()) {
            System.out.println(String.format("%-15s | %-12s | %-15s | %-6d | %s",
                    simbolo.getLexema(),
                    simbolo.getTipoToken(),
                    simbolo.getTipoDato(),
                    simbolo.getLinea(),
                    simbolo.esReservada() ? "Sí" : "No"));
        }

        System.out.println("=".repeat(100));
    }

    /**
     * Muestra un resumen estadístico de la tabla
     */
    public void mostrarEstadisticas() {
        long palabrasReservadas = contarPalabrasReservadas();
        long identificadores = contarIdentificadores();
        long numeros = contarNumeros();
        long decimales = contarDecimales();

        System.out.println("\n" + "=".repeat(60));
        System.out.println("ESTADÍSTICAS DE LA TABLA DE SÍMBOLOS");
        System.out.println("=".repeat(60));
        System.out.println("Total de símbolos:        " + tabla.size());
        System.out.println("Palabras reservadas:      " + palabrasReservadas);
        System.out.println("Identificadores (ID):     " + identificadores);
        System.out.println("Números (NUM):            " + numeros);
        System.out.println("Decimales (DECIMAL):      " + decimales);
        System.out.println("=".repeat(60));
    }
}
