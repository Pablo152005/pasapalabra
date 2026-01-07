import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;
import java.util.Scanner;
/**
 * Juego de Pasapalabra en consola del VScode
 *
 * Los requisitos que te voy a pedir son:
 * - Registro de usuario (nombre, edad, correo).
 * - Lectura de preguntas desde fichero según nivel (formato: Letra;Pregunta;Respuesta).
 * - Selección aleatoria de una pregunta por letra si hay varias en el fichero.
 * - Juego A-Z con opción "Pasapalabra".
 * - Estados por letra: 0 no planteada, 1 acertada, 2 fallada, 3 pasapalabra.
 * - Segunda vuelta opcional con las letras pendientes.
 * - Guardado del resultado en marcadorUsuario.txt con el formato: correo;Aciertos;Fallos;Pasapalabras;Nivel;
 * - No se usan estructuras no vistas (no ArrayList, no HashMap...). Solo arrays, matriz, Strings y tipos básicos.
 */
public class Pasapalabra {
    /**
     * Esto lee el fichero que indica (formato Letra;Pregunta;Respuesta).
     * Devuelve una matriz de 26 filas y 4 columnas:
     * [i][0] letra
     * [i][1] pregunta
     * [i][2] respuesta
     * [i][3] estado (0 no planteada, 1 acertada, 2 fallada, 3 pasapalabra), esto se guarda como String
     * @param nombreFichero ruta del fichero a leer
     * @return matriz 26x4 con el rosco preparado
     */
    public static String[][] cargarDatos(String nombreFichero) {
        int totalLineas = contarLineas(nombreFichero);
        if (totalLineas < 0) { // -1 = no existe / no se pudo abrir
            System.out.println("No se pudo abrir el fichero: " + nombreFichero);
            return null;
}
// Si totalLineas == 0, no devolvemos null todavía: puede haber líneas vacías o con formato raro.
// Seguimos y después validamos.
        // Guardamos todas las entradas del fichero en arrays simples (sin colecciones)
        String[] letras = new String[totalLineas];
        String[] preguntas = new String[totalLineas];
        String[] respuestas = new String[totalLineas];

        int n = 0; // numero real de líneas válidas
        Scanner sc = null;

        try {
            sc = new Scanner(new File(nombreFichero));
            while (sc.hasNextLine() && n < totalLineas) {
                String linea = sc.nextLine().trim();
                if (linea.isEmpty()) continue;

                // Esperado: Letra;Pregunta;Respuesta
                String[] partes = linea.split(";");
                if (partes.length < 3) continue;

                String letra = partes[0].trim().toUpperCase();
                String pregunta = partes[1].trim();
                String respuesta = partes[2].trim();

                // Validaciones básicas
                if (letra.length() != 1) continue;
                char c = letra.charAt(0);
                if (c < 'A' || c > 'Z') continue;

                letras[n] = letra;
                preguntas[n] = pregunta;
                respuestas[n] = respuesta;
                n++;
            }
        } catch (FileNotFoundException e) {
            System.out.println("Fichero no encontrado: " + nombreFichero);
            return null;
        } finally {
            if (sc != null) sc.close();
        }

        // Matriz rosco final 26x4
        String[][] rosco = new String[26][4];
        for (int i = 0; i < 26; i++) {
            rosco[i][0] = String.valueOf((char) ('A' + i));
            rosco[i][1] = "";   // pregunta
            rosco[i][2] = "";   // respuesta
            rosco[i][3] = "0";  // estado inicial
        }

        // Elegir una pregunta al azar por letra (si hay varias)
        Random rnd = new Random();
        for (int i = 0; i < 26; i++) {
            String letraObjetivo = rosco[i][0];

            int count = 0;
            for (int k = 0; k < n; k++) {
                if (letraObjetivo.equals(letras[k])) count++;
            }

            if (count == 0) {
                // Si falta esa letra en el fichero, lo dejamos marcado
                rosco[i][1] = "(NO HAY PREGUNTA PARA ESTA LETRA EN EL FICHERO)";
                rosco[i][2] = "";
            } else {
                int elegido = rnd.nextInt(count); // 0..count-1
                int visto = 0;
                for (int k = 0; k < n; k++) {
                    if (letraObjetivo.equals(letras[k])) {
                        if (visto == elegido) {
                            rosco[i][1] = preguntas[k];
                            rosco[i][2] = respuestas[k];
                            break;
                        }
                        visto++;
                    }
                }
            }
        }

        return rosco;
    }
    /**
     * Guarda el resultado final en el fichero marcadorUsuario.txt con el formato:
     * correoUsuario;Aciertos;Fallos;Pasapalabras;Nivel;
     *
     * @param nombreFichero ruta del fichero donde se guardan partidas
     * @param correoUsuario correo del usuario
     * @param aciertos número de aciertos
     * @param fallos número de fallos
     * @param pasapalabras número de pasapalabras (pendientes al finalizar)
     * @param nivel nivel de dificultad elegido
     */
    public static void guardarDatosPartida(String nombreFichero, String correoUsuario,
                                          int aciertos, int fallos, int pasapalabras, String nivel) {
        FileWriter fw = null;
        try {
            // append=true para ir acumulando partidas
            fw = new FileWriter(nombreFichero, true);
            fw.write(correoUsuario + ";" + aciertos + ";" + fallos + ";" + pasapalabras + ";" + nivel + ";\n");
        } catch (IOException e) {
            System.out.println("Error al escribir en el marcador: " + e.getMessage());
        } finally {
            if (fw != null) {
                try { fw.close(); } catch (IOException ignored) {}
            }
        }
    }


    //  MAIN: LÓGICA DEL JUEGO
    /**
     * Método principal: registro, elección de nivel, carga del rosco, juego y guardado final.
     * @param args argumentos (no se usan)
     */
    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);

        System.out.println("=== Juguemos al PASAPALABRA ===");

        // 1) Registro
        String nombre = leerNoVacio(teclado, "Nombre: ");
        int edad = leerEdad(teclado, "Edad: ");
        String correo = leerEmail(teclado, "Correo: ");

        // 2) Menú básico (jugar / estadísticas / salir)
        while (true) {
            System.out.println("\nMenú:");
            System.out.println("1) Jugar");
            System.out.println("2) Estadísticas (por correo)");
            System.out.println("3) Salir");

            int opcion = leerOpcion(teclado, "Elige opción (1-3): ", 1, 3);

            if (opcion == 3) {
                System.out.println("Vale, nos vemos. ¡Suerte, " + nombre + "!");
                break;
            }

            if (opcion == 2) {
                mostrarEstadisticas("data/marcadorUsuario.txt", correo);
                continue;
            }

            // 3) Elegir nivel y cargar rosco
            String nivel = elegirNivel(teclado);
            String fichero = ficheroPorNivel(nivel);

            System.out.println("Directorio actual: " + new File(".").getAbsolutePath());
            System.out.println("Fichero antes: " + fichero);
            System.out.println("Existe antes? " + new File(fichero).exists());

            fichero = resolverRuta(fichero);

            System.out.println("Fichero después: " + fichero);
            System.out.println("Existe después? " + new File(fichero).exists());

            String[][] rosco = cargarDatos(fichero);
            if (rosco == null) {
                System.out.println("No se pudo cargar el rosco. Revisa el fichero: " + fichero);
                continue;
            }

            // 4) Jugar
            jugarRosco(teclado, rosco);

            // 5) Calcular resultados
            int aciertos = 0, fallos = 0, pasapalabras = 0;
            for (int i = 0; i < 26; i++) {
                if ("1".equals(rosco[i][3])) aciertos++;
                else if ("2".equals(rosco[i][3])) fallos++;
                else if ("3".equals(rosco[i][3]) || "0".equals(rosco[i][3])) pasapalabras++;
            }

            // 6) Mostrar y guardar
            System.out.println("\n=== RESULTADO FINAL ===");
            System.out.println("Aciertos: " + aciertos);
            System.out.println("Fallos: " + fallos);
            System.out.println("Pasapalabras (pendientes): " + pasapalabras);

            guardarDatosPartida("data/marcadorUsuario.txt", correo, aciertos, fallos, pasapalabras, nivel);
            System.out.println("Partida guardada en data/marcadorUsuario.txt");
        }

        teclado.close();
    }


    //  JUEGO DEL ROSCO
    /**
     * Juega el rosco:
     * - Primera vuelta A-Z
     * - Luego pregunta si quiere seguir hasta completar (pendientes: estado 0 o 3)
     *
     * @param teclado scanner de entrada
     * @param rosco matriz 26x4 del juego
     */
    private static void jugarRosco(Scanner teclado, String[][] rosco) {
        System.out.println("\nArrancamos. Si no sabes, escribe: Pasapalabra");

        // Primera vuelta completa
        for (int i = 0; i < 26; i++) {
            if ("0".equals(rosco[i][3]) || "3".equals(rosco[i][3])) {
                preguntarLetra(teclado, rosco, i);
            }
        }

        // Vueltas extra mientras haya pendientes
        while (hayPendientes(rosco)) {
            System.out.print("\n¿Quieres seguir con las pendientes? (s/n): ");
            String r = teclado.nextLine().trim();

            if (!r.equalsIgnoreCase("s") && !r.equalsIgnoreCase("si") && !r.equalsIgnoreCase("sí")) {
                break;
            }

            for (int i = 0; i < 26; i++) {
                if ("0".equals(rosco[i][3]) || "3".equals(rosco[i][3])) {
                    preguntarLetra(teclado, rosco, i);
                }
            }
        }
    }

    /**
     * Le planteamos una pregunta y actualiza el estado:
     * 1 si acierta
     * 2 si falla
     * 3 si dice "Pasapalabra"
     *
     * La comparación de respuestas ignora mayúsculas/minúsculas.
     *
     * @param teclado scanner de entrada
     * @param rosco matriz 26x4
     * @param i índice de la letra (0..25)
     */
    private static void preguntarLetra(Scanner teclado, String[][] rosco, int i) {
        String letra = rosco[i][0];
        String pregunta = rosco[i][1];
        String correcta = rosco[i][2];

        System.out.println("\nCon la " + letra + ": " + pregunta);
        System.out.print("Respuesta: ");
        String respuesta = teclado.nextLine().trim();

        if (respuesta.equalsIgnoreCase("pasapalabra")) {
            rosco[i][3] = "3";
            System.out.println("→ Vale, la dejamos pendiente.");
            return;
        }

        // Si por cualquier razón no hay respuesta correcta, cuenta como fallo
        if (correcta == null || correcta.trim().isEmpty()) {
            rosco[i][3] = "2";
            System.out.println("→ Fallo (no hay respuesta definida en el fichero).");
            return;
        }

        if (respuesta.equalsIgnoreCase(correcta.trim())) {
            rosco[i][3] = "1";
            System.out.println("→ Bien, correcto.");
        } else {
            rosco[i][3] = "2";
            System.out.println("→ No. La correcta era: " + correcta);
        }
    }

    /**
     * Indica si aún quedan letras por responder.
     * Pendiente = estado 0 o 3.
     *
     * @param rosco matriz del juego
     * @return true si hay pendientes
     */
    private static boolean hayPendientes(String[][] rosco) {
        for (int i = 0; i < 26; i++) {
            if ("0".equals(rosco[i][3]) || "3".equals(rosco[i][3])) return true;
        }
        return false;
    }


    //  ESTADÍSTICAS 
    /**
     * Muestra estadísticas básicas del usuario por correo:
     * - lista de partidas guardadas
     * - número de partidas
     * - media de aciertos
     * - mejor marca
     *
     * @param ficheroMarcador ruta del marcador
     * @param correo correo del usuario
     */
    private static void mostrarEstadisticas(String ficheroMarcador, String correo) {
        File f = new File(ficheroMarcador);
        if (!f.exists()) {
            System.out.println("Aún no existe el marcador (data/marcadorUsuario.txt). Juega una partida primero.");
            return;
        }

        Scanner sc = null;
        try {
            sc = new Scanner(f);
            System.out.println("\n=== Estadísticas para: " + correo + " ===");

            int partidas = 0;
            int sumaA = 0;
            int mejorA = -1;

            while (sc.hasNextLine()) {
                String linea = sc.nextLine().trim();
                if (linea.isEmpty()) continue;

                // correo;Aciertos;Fallos;Pasapalabras;Nivel;
                String[] p = linea.split(";");
                if (p.length < 5) continue;

                if (p[0].trim().equalsIgnoreCase(correo.trim())) {
                    int aciertos = toIntSafe(p[1]);
                    int fallos = toIntSafe(p[2]);
                    int pasas = toIntSafe(p[3]);
                    String nivel = p[4];

                    partidas++;
                    sumaA += aciertos;
                    if (aciertos > mejorA) mejorA = aciertos;

                    System.out.println("- Nivel: " + nivel + " | Aciertos: " + aciertos +
                            " | Fallos: " + fallos + " | Pasapalabras: " + pasas);
                }
            }

            if (partidas == 0) {
                System.out.println("No hay partidas guardadas para este correo.");
            } else {
                double media = sumaA / (double) partidas;
                System.out.println("\nResumen rápido:");
                System.out.println("Partidas: " + partidas);
                System.out.println("Media aciertos: " + media);
                System.out.println("Mejor marca: " + mejorA);
            }

        } catch (FileNotFoundException e) {
            System.out.println("No se pudo leer el marcador: " + e.getMessage());
        } finally {
            if (sc != null) sc.close();
        }
    }

    private static int toIntSafe(String s) {
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { return 0; }
    }


    //  UTILIDADES DE ENTRADA
    /**
     * Lee un string no vacío.
     * @param teclado scanner
     * @param msg mensaje
     * @return texto no vacío
     */
    private static String leerNoVacio(Scanner teclado, String msg) {
        while (true) {
            System.out.print(msg);
            String s = teclado.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("No puede estar vacío.");
        }
    }

    /**
     * Lee una edad válida (>= 0).
     * @param teclado scanner
     * @param msg mensaje
     * @return edad
     */
    private static int leerEdad(Scanner teclado, String msg) {
        while (true) {
            System.out.print(msg);
            String s = teclado.nextLine().trim();
            try {
                int edad = Integer.parseInt(s);
                if (edad >= 0) return edad;
            } catch (Exception ignored) {}
            System.out.println("Edad inválida. Debe ser un número >= 0.");
        }
    }

    /**
     * Lee un correo con validación simple.
     * @param teclado scanner
     * @param msg mensaje
     * @return correo válido
     */
    private static String leerEmail(Scanner teclado, String msg) {
        while (true) {
            System.out.print(msg);
            String correo = teclado.nextLine().trim();
            if (esEmailValidoSimple(correo)) return correo;
            System.out.println("Correo inválido. Ejemplo: pepe@correo.com");
        }
    }

    /**
     * Validación simple de correo (sin regex) para mantenerlo fácil.
     * @param correo correo a validar
     * @return true si parece válido
     */
    private static boolean esEmailValidoSimple(String correo) {
        if (correo == null) return false;
        correo = correo.trim();
        if (correo.isEmpty()) return false;
        if (correo.contains(" ")) return false;

        int arroba = correo.indexOf('@');
        if (arroba <= 0) return false;

        int punto = correo.lastIndexOf('.');
        if (punto <= arroba + 1) return false;
        if (punto >= correo.length() - 1) return false;

        return true;
    }

    /**
     * Lee una opción numérica entre min y max.
     * @param teclado scanner
     * @param msg mensaje
     * @param min mínimo
     * @param max máximo
     * @return opción válida
     */
    private static int leerOpcion(Scanner teclado, String msg, int min, int max) {
        while (true) {
            System.out.print(msg);
            String s = teclado.nextLine().trim();
            try {
                int op = Integer.parseInt(s);
                if (op >= min && op <= max) return op;
            } catch (Exception ignored) {}
            System.out.println("Opción inválida.");
        }
    }

    /**
     * Permite elegir nivel de dificultad.
     * @param teclado scanner
     * @return nivel ("infantil", "facil", "medio", "avanzado")
     */
    private static String elegirNivel(Scanner teclado) {
        System.out.println("\nDificultad disponible:");
        System.out.println("1) infantil");
        System.out.println("2) fácil");
        System.out.println("3) medio");
        System.out.println("4) avanzado");

        int op = leerOpcion(teclado, "Elige nivel (1-4): ", 1, 4);
        if (op == 1) return "infantil";
        if (op == 2) return "facil";
        if (op == 3) return "medio";
        return "avanzado";
    }

    /**
     * Devuelve la ruta del fichero según el nivel.
     * Ojo: aquí está ajustado a la carpeta data/.
     *
     * @param nivel nivel elegido
     * @return ruta del fichero
     */
    private static String ficheroPorNivel(String nivel) {
    if (nivel.equalsIgnoreCase("infantil")) return resolverRuta("data/rosco_infantil.txt");
    if (nivel.equalsIgnoreCase("facil")) return resolverRuta("data/rosco_facil.txt");
    if (nivel.equalsIgnoreCase("medio")) return resolverRuta("data/rosco_medio.txt");
    return resolverRuta("data/rosco_avanzado.txt");
}
    /**
     * Cuenta líneas del fichero.
     * @param nombreFichero ruta del fichero
     * @return número de líneas o -1 si no existe
     */
    private static int contarLineas(String nombreFichero) {
        Scanner sc = null;
        int c = 0;
        try {
            sc = new Scanner(new File(nombreFichero));
            while (sc.hasNextLine()) {
                sc.nextLine();
                c++;
            }
        } catch (FileNotFoundException e) {
            return -1;
        } finally {
            if (sc != null) sc.close();
        }
        return c;

//  UTILIDADES PARA RUTAS
private static String rutaValida(String ruta) {
    File f = new File(ruta);
    if (f.exists() && f.isFile()) return ruta;
    return null;
}

private static String resolverRuta(String ruta) {
    // Intenta desde la raíz del proyecto
    String r1 = rutaValida(ruta);
    if (r1 != null) return r1;

    // Intenta si el programa se ejecuta desde /bin
    String r2 = rutaValida("../" + ruta);
    if (r2 != null) return r2;

    return ruta;
}

}
