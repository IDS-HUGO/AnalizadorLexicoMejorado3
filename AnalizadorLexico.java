import java.util.ArrayList;
import java.util.List;

// 1. Clase para representar el Token (Componente Léxico)
class Token {
    String tipo;
    String lexeme;

    public Token(String tipo, String lexeme) {
        this.tipo = tipo;
        this.lexeme = lexeme;
    }

    @Override
    public String toString() {
        return String.format("<%s, \"%s\">", tipo, lexeme);
    }

    public String getTipo() { return tipo; }
    public String getLexeme() { return lexeme; }
}

public class AnalizadorLexico {

    // 2. Definición de la Tabla de Transición
    // Columnas: 0=Letra, 1=Dígito, 2=Punto(.), 3=Espacio/Otro
    // Estados: 0=Inicio, 1=ID, 2=NUM, 3=DECIMAL, 4=Aceptar ID, 5=Aceptar NUM, 6=Aceptar DECIMAL
    private static final int[][] TABLA = {
        //  L   D   .   O
        {   1,  2,  0,  0  }, // S0: Inicio
        {   1,  1,  4,  4  }, // S1: Construyendo ID (acepta L o D)
        {  -1,  2,  3,  5  }, // S2: Construyendo NUM (solo acepta D o .)
        {  -1,  3,  -1, 6  }  // S3: Construyendo DECIMAL (solo acepta D)
    };

    // Tabla de Símbolos
    private TablaSimbolos tablaSimbolos;
    private int lineaActual;

    public AnalizadorLexico() {
        this.tablaSimbolos = new TablaSimbolos();
        this.lineaActual = 1;
    }

    // Mapeo de categorías (incluyendo el punto)
    private int getCategoria(char c) {
        if (Character.isLetter(c) || c == '_' || c == '$') return 0;
        if (Character.isDigit(c))  return 1;
        if (c == '.')              return 2; // Punto para decimales
        return 3; // Espacios, puntos, comas, etc.
    }

    public List<Token> escanear(String entrada) {
        List<Token> tokens = new ArrayList<>();
        int estadoActual = 0;
        StringBuilder lexemaActual = new StringBuilder();
        int i = 0;

        // Simulamos el manejo del buffer de entrada con un puntero 'i'
        while (i < entrada.length()) {
            char c = entrada.charAt(i);
            
            // Contar líneas (opcional, para mejor reporte de errores)
            if (c == '\n') {
                lineaActual++;
                i++;
                continue;
            }

            int cat = getCategoria(c);
            int siguienteEstado = TABLA[estadoActual][cat];

            if (siguienteEstado == -1) {
                System.err.println("Error Léxico en línea " + lineaActual + ": Carácter inesperado '" + c + "'");
                i++;
                estadoActual = 0;
                lexemaActual.setLength(0);
                continue;
            }

            // Lógica de transición
            if (siguienteEstado == 4) { // Aceptar ID
                String lexema = lexemaActual.toString();
                // Consultar la tabla de símbolos
                Simbolo simb = tablaSimbolos.insertarOBuscar(lexema, "ID", lineaActual);
                tokens.add(new Token(simb.getTipoToken(), lexema));
                lexemaActual.setLength(0);
                estadoActual = 0;
                // No incrementamos 'i' para que el delimitador se procese en S0
            } else if (siguienteEstado == 5) { // Aceptar NUM
                String lexema = lexemaActual.toString();
                Simbolo simb = tablaSimbolos.insertarOBuscar(lexema, "NUM", lineaActual);
                tokens.add(new Token("NUM", lexema));
                lexemaActual.setLength(0);
                estadoActual = 0;
            } else if (siguienteEstado == 6) { // Aceptar DECIMAL
                String lexema = lexemaActual.toString();
                Simbolo simb = tablaSimbolos.insertarOBuscar(lexema, "DECIMAL", lineaActual);
                tokens.add(new Token("DECIMAL", lexema));
                lexemaActual.setLength(0);
                estadoActual = 0;
            } else {
                // Seguir acumulando caracteres en el estado actual (S1, S2 o S3)
                if (siguienteEstado != 0) {
                    lexemaActual.append(c);
                }
                estadoActual = siguienteEstado;
                i++; // Avanzar puntero
            }
        }

        // Procesar el último token si quedó algo en el buffer al terminar el string
        if (lexemaActual.length() > 0) {
            String lexema = lexemaActual.toString();
            if (estadoActual == 1) {
                // Es un identificador
                Simbolo simb = tablaSimbolos.insertarOBuscar(lexema, "ID", lineaActual);
                tokens.add(new Token(simb.getTipoToken(), lexema));
            } else if (estadoActual == 2) {
                // Es un número
                Simbolo simb = tablaSimbolos.insertarOBuscar(lexema, "NUM", lineaActual);
                tokens.add(new Token("NUM", lexema));
            } else if (estadoActual == 3) {
                // Es un decimal
                Simbolo simb = tablaSimbolos.insertarOBuscar(lexema, "DECIMAL", lineaActual);
                tokens.add(new Token("DECIMAL", lexema));
            }
        }

        return tokens;
    }

    /**
     * Obtiene la tabla de símbolos para consultas posteriores
     */
    public TablaSimbolos getTablaSimbolos() {
        return tablaSimbolos;
    }

    public static void main(String[] args) {
        AnalizadorLexico lexer = new AnalizadorLexico();
        String codigo = "Suma2 = 100; contador = 25; _patito1 = 50; $temperatura = 24.5; x = 5.25; y = 10; precio = 99.99; medida1 = 3.14159; valor = 0.5; cantidad = 1000; _hugodev_$ = 42; total = 12345.67; if while else int float; _.var = 0.001;";
        
        System.out.println("================== ANALIZADOR LEXICO CON TABLA DE SÍMBOLOS ==================");
        System.out.println("\nEntrada: " + codigo);
        
        List<Token> resultado = lexer.escanear(codigo);
        
        System.out.println("\n=================== TOKENS ENCONTRADOS ===================");
        for (Token t : resultado) {
            System.out.println(t);
        }
        System.out.println("=========================================================");

        // Mostrar la tabla de símbolos completa
        lexer.getTablaSimbolos().mostrarTabla();

        // Mostrar estadísticas
        lexer.getTablaSimbolos().mostrarEstadisticas();
    }
}
