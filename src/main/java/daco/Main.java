package daco;

import java.io.IOException;

/**
 * ╔══════════════════════════════════════════════════════════════════╗
 * ║     DYNAMIC ANT COLONY OPTIMIZATION (DACO) - Punto de Entrada  ║
 * ╠══════════════════════════════════════════════════════════════════╣
 * ║                                                                  ║
 * ║  Lee los datos de entrada desde un archivo de texto (input.txt)  ║
 * ║  que contiene los parámetros del algoritmo y las coordenadas     ║
 * ║  de las ciudades.                                                ║
 * ║                                                                  ║
 * ║  Uso:                                                            ║
 * ║    java daco.Main                    (usa input.txt por defecto) ║
 * ║    java daco.Main ruta/archivo.txt   (usa archivo personalizado) ║
 * ║                                                                  ║
 * ╚══════════════════════════════════════════════════════════════════╝
 *
 * @author DACO Project
 */
public class Main {

    public static void main(String[] args) {

        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════╗");
        System.out.println("  ║   🐜  DYNAMIC ANT COLONY OPTIMIZATION  🐜      ║");
        System.out.println("  ║         Algoritmo DACO para DTSP                ║");
        System.out.println("  ╚══════════════════════════════════════════════════╝");
        System.out.println();

        // Determinar el archivo de entrada
        String archivoEntrada = "input.txt";
        if (args.length > 0) {
            archivoEntrada = args[0];
        }

        System.out.println("  Leyendo datos desde: " + archivoEntrada);
        System.out.println();

        try {
            // ===== LEER DATOS DESDE ARCHIVO =====
            LectorArchivo.DatosEntrada datos = LectorArchivo.leer(archivoEntrada);
            Parametros params = datos.getParametros();
            Ciudad[] ciudades = datos.getCiudades();

            System.out.printf("  Ciudades cargadas: %d%n", ciudades.length);
            System.out.println();

            // ===== EJECUTAR DACO =====
            DACOSolver solver = new DACOSolver(params, ciudades);
            solver.ejecutar();

            System.out.println();
            System.out.println("  ╔══════════════════════════════════════════════════╗");
            System.out.println("  ║          ✅  EJECUCIÓN COMPLETADA  ✅           ║");
            System.out.println("  ╚══════════════════════════════════════════════════╝");

        } catch (IOException e) {
            System.out.println();
            System.out.println("  ╔══════════════════════════════════════════════════╗");
            System.out.println("  ║          ❌  ERROR AL LEER ARCHIVO  ❌          ║");
            System.out.println("  ╚══════════════════════════════════════════════════╝");
            System.out.println("  " + e.getMessage());
            System.out.println();
            System.out.println("  Asegurate de que el archivo '" + archivoEntrada + "' existe");
            System.out.println("  y tiene el formato correcto. Ejemplo:");
            System.out.println();
            System.out.println("    # Parametros");
            System.out.println("    numHormigas=10");
            System.out.println("    alpha=1.0");
            System.out.println("    maxIteraciones=50");
            System.out.println();
            System.out.println("    # Ciudades (id, x, y)");
            System.out.println("    ciudad,72.76,68.32");
            System.out.println("    ciudad,30.87,27.71");
            System.exit(1);
        }
    }
}
