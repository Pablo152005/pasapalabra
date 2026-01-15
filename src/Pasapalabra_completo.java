import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;
import java.util.Scanner;

public class Pasapalabra_completo {
    public static String[][] cargarDatos(String nombreFichero) {
        int totalLineas = contarLineas(nombreFichero);
        if (totalLineas < 0) { // -1 = no existe / no se pudo abrir
            System.out.println("No se pudo abrir el fichero: " + nombreFichero);
            return null;
        }
        // Si totalLineas es 0, no devolvemos null todavía: puede haber líneas vacías o con formato raro.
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
    public static void guardarDatosPartida(String nombreFichero, String correoUsuario,
                                           int aciertos, int fallos, int pasapalabras, String nivel) {
        FileWriter fw = null;
        String ficheroMarcador = resolverRuta(nombreFichero);
        try {
            fw = new FileWriter(ficheroMarcador, true);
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
                mostrarEstadisticas(resolverRuta(".../data/marcadorUsuario.txt"), correo);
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

            guardarDatosPartida(".../data/marcadorUsuario.txt", correo, aciertos, fallos, pasapalabras, nivel);
            System.out.println("Partida guardada en .../data/marcadorUsuario.txt");
        }

        teclado.close();
    }

    //  JUEGO DEL ROSCO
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

        if (respuesta.equalsIgnoreCase(correcta.trim())) {
            rosco[i][3] = "1";
            System.out.println("→ Bien, correcto.");
        } else {
            rosco[i][3] = "2";
            System.out.println("→ No. La correcta era: " + correcta);
        }
    }

    private static boolean hayPendientes(String[][] rosco) {
        for (int i = 0; i < 26; i++) {
            if ("0".equals(rosco[i][3]) || "3".equals(rosco[i][3])) return true;
        }
        return false;
    }

    //  ESTADÍSTICAS
    private static void mostrarEstadisticas(String ficheroMarcador, String correo) {
        File f = new File(ficheroMarcador);
        if (!f.exists()) {
            System.out.println("Aún no existe el marcador (.../data/marcadorUsuario.txt). Juega una partida primero.");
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
    private static String leerNoVacio(Scanner teclado, String msg) {
        while (true) {
            System.out.print(msg);
            String s = teclado.nextLine();
            if (!s.isEmpty()) return s;
            System.out.println("No puede estar vacío.");
        }
    }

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

    private static String leerEmail(Scanner teclado, String msg) {
        while (true) {
            System.out.print(msg);
            String correo = teclado.nextLine().trim();
            if (esEmailValidoSimple(correo)) return correo;
            System.out.println("Correo inválido. Ejemplo: pepe@correo.com");
        }
    }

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

    private static String ficheroPorNivel(String nivel) {
        if (nivel.equalsIgnoreCase("infantil")) return resolverRuta("data/rosco_infantil.txt");
        if (nivel.equalsIgnoreCase("facil")) return resolverRuta("data/rosco_facil.txt");
        if (nivel.equalsIgnoreCase("medio")) return resolverRuta("data/rosco_medio.txt");
        return resolverRuta("data/rosco_avanzado.txt");
    }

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
    }

    //  UTILIDADES PARA RUTAS
    private static String rutaValida(String ruta) {
        try {
            File f = new File(ruta);
            if (f.exists() && f.isFile()) {
                return f.getCanonicalPath();
            }
        } catch (Exception e) {
        }
        return null;
    }

    private static String resolverRuta(String ruta) {
        // 1) Si ya es válida tal cual (relativa o absoluta), listo
        String ok = rutaValida(ruta);
        if (ok != null) return ok;

        // 2) Probar desde el directorio actual de ejecución (cwd)
        String base = System.getProperty("user.dir");
        if (base != null) {
            ok = rutaValida(base + File.separator + ruta);
            if (ok != null) return ok;

            // 3) Subir varios niveles y probar la ruta (por si el cwd no es el esperado)
            File dir = new File(base);
            for (int i = 0; i < 8 && dir != null; i++) {
                dir = dir.getParentFile();
                if (dir == null) break;

                ok = rutaValida(dir.getPath() + File.separator + ruta);
                if (ok != null) return ok;
            }

            // 4) Plan B: buscar el archivo por nombre en carpetas cercanas
            String encontrado = buscarPorNombreDesde(base, nombreArchivo(ruta), 5);
            if (encontrado != null) return encontrado;
        }

        // Si no se encuentra, devolver la original (y cargarDatos ya avisará)
        return ruta;
    }
     static String nombreArchivo(String ruta) {
        if (ruta == null) return null;
        ruta = ruta.replace('\\', '/');
        int pos = ruta.lastIndexOf('/');
        return (pos >= 0) ? ruta.substring(pos + 1) : ruta;
    }

    static String buscarPorNombreDesde(String base, String fileName, int maxDepth) {
        if (base == null || fileName == null) return null;

        File dir = new File(base);

        // Probamos en base y subiendo padres
        for (int up = 0; up < 6 && dir != null; up++) {
            String encontrado = buscarRec(dir, fileName, 0, maxDepth);
            if (encontrado != null) return encontrado;
            dir = dir.getParentFile();
        }
        return null;
    }

    static String buscarRec(File dir, String fileName, int depth, int maxDepth) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return null;
        if (depth > maxDepth) return null;

        File[] lista = dir.listFiles();
        if (lista == null) return null;

        for (File f : lista) {
            if (f.isFile() && f.getName().equalsIgnoreCase(fileName)) {
                try {
                    return f.getCanonicalPath();
                } catch (Exception e) {
                    return f.getAbsolutePath();
                }
            }
        }

        for (File f : lista) {
            if (f.isDirectory()) {
                String n = f.getName().toLowerCase();
                if (n.equals(".git") || n.equals("bin") || n.equals("out") || n.equals("target") || n.equals(".vscode")) {
                    continue;
                }
                String res = buscarRec(f, fileName, depth + 1, maxDepth);
                if (res != null) return res;
            }
        }

        return null;
    }
}

