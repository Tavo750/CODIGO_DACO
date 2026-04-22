package daco;

import java.util.Random;

/**
 * Implementación del algoritmo Dynamic Ant Colony Optimization (DACO).
 *
 * Este solver aplica ACO al Problema del Viajante (TSP) en un entorno dinámico,
 * donde las posiciones de las ciudades pueden cambiar periódicamente.
 *
 * Características principales:
 * - Construcción de soluciones por colonia de hormigas con regla probabilística
 * - Evaporación y depósito de feromonas
 * - Detección de cambios dinámicos en el entorno
 * - Suavizado de feromonas (pheromone smoothing) para adaptación
 * - Re-evaluación de la mejor solución global tras cambios
 */
public class DACOSolver {

    private final Parametros params;
    private final Grafo grafo;
    private final Hormiga[] hormigas;
    private final Random random;

    // Mejor solución global
    private int[] mejorRutaGlobal;
    private double mejorDistanciaGlobal;

    // Estadísticas
    private double[] historialMejorDistancia;
    private int numCambiosDinamicos;

    /**
     * Constructor con generación aleatoria de ciudades.
     */
    public DACOSolver(Parametros params) {
        this(params, null);
    }

    /**
     * Constructor que acepta ciudades desde un archivo externo.
     * Si ciudadesExternas es null, genera ciudades aleatorias.
     */
    public DACOSolver(Parametros params, Ciudad[] ciudadesExternas) {
        this.params = params;
        this.random = new Random(params.getSemilla());

        // Usar ciudades del archivo o generar aleatorias
        Ciudad[] ciudades;
        if (ciudadesExternas != null) {
            ciudades = ciudadesExternas;
        } else {
            ciudades = generarCiudadesAleatorias();
        }
        this.grafo = new Grafo(ciudades, params.getTauInicial(), random);

        // Crear colonia de hormigas
        this.hormigas = new Hormiga[params.getNumHormigas()];
        for (int i = 0; i < params.getNumHormigas(); i++) {
            hormigas[i] = new Hormiga(i, grafo, params.getAlpha(), params.getBeta(), random);
        }

        this.mejorDistanciaGlobal = Double.MAX_VALUE;
        this.historialMejorDistancia = new double[params.getMaxIteraciones()];
        this.numCambiosDinamicos = 0;
    }

    /**
     * Genera las ciudades con coordenadas aleatorias dentro del mapa.
     */
    private Ciudad[] generarCiudadesAleatorias() {
        Ciudad[] ciudades = new Ciudad[params.getNumCiudades()];
        for (int i = 0; i < params.getNumCiudades(); i++) {
            double x = random.nextDouble() * params.getAnchoMapa();
            double y = random.nextDouble() * params.getAltoMapa();
            ciudades[i] = new Ciudad(i, x, y);
        }
        return ciudades;
    }

    /**
     * Ejecuta el algoritmo DACO completo.
     *
     * El bucle principal sigue estos pasos en cada iteración:
     * 1. Detectar y aplicar cambios dinámicos (si corresponde)
     * 2. Cada hormiga construye una solución
     * 3. Buscar la mejor solución de la iteración
     * 4. Actualizar feromonas (evaporación + depósito)
     */
    public void ejecutar() {
        imprimirDatosEntrada();
        imprimirEncabezado();

        long tiempoInicio = System.currentTimeMillis();

        for (int iter = 1; iter <= params.getMaxIteraciones(); iter++) {

            // ===== Paso 1: Detectar y aplicar cambios dinámicos =====
            if (iter > 1 && iter % params.getFrecuenciaCambio() == 0) {
                aplicarCambioDinamico();
            }

            // ===== Paso 2: Construcción de soluciones =====
            for (Hormiga hormiga : hormigas) {
                hormiga.construirSolucion();
            }

            // ===== Paso 3: Encontrar la mejor solución de esta iteración =====
            Hormiga mejorHormigaIter = encontrarMejorHormiga();
            boolean nuevaMejor = false;

            if (mejorHormigaIter.getDistanciaRuta() < mejorDistanciaGlobal) {
                mejorRutaGlobal = mejorHormigaIter.getRuta().clone();
                mejorDistanciaGlobal = mejorHormigaIter.getDistanciaRuta();
                nuevaMejor = true;
            }

            historialMejorDistancia[iter - 1] = mejorDistanciaGlobal;

            // ===== Paso 4: Actualización de feromonas =====
            actualizarFeromonas();

            // ===== Imprimir progreso =====
            if (iter % 10 == 0 || iter == 1 || nuevaMejor) {
                imprimirProgreso(iter, mejorHormigaIter.getDistanciaRuta(), nuevaMejor);
            }
        }

        long tiempoFin = System.currentTimeMillis();
        imprimirResultados(tiempoFin - tiempoInicio);
    }

    /**
     * Aplica un cambio dinámico al entorno y realiza suavizado de feromonas.
     */
    private void aplicarCambioDinamico() {
        numCambiosDinamicos++;

        // 1. Desplazar ciudades aleatoriamente
        grafo.aplicarCambioDinamico(params.getMagnitudCambio());

        // 2. Suavizado de feromonas
        grafo.suavizarFeromonas(params.getPsi());

        // 3. Re-evaluar la mejor ruta global con las nuevas distancias
        if (mejorRutaGlobal != null) {
            double nuevaDistancia = grafo.calcularDistanciaRuta(mejorRutaGlobal);
            System.out.printf("  ║  Mejor ruta re-evaluada: %.2f → %.2f%n",
                              mejorDistanciaGlobal, nuevaDistancia);
            mejorDistanciaGlobal = nuevaDistancia;
        }
    }

    /**
     * Encuentra la hormiga con la mejor (menor distancia) solución.
     */
    private Hormiga encontrarMejorHormiga() {
        Hormiga mejor = hormigas[0];
        for (int i = 1; i < hormigas.length; i++) {
            if (hormigas[i].getDistanciaRuta() < mejor.getDistanciaRuta()) {
                mejor = hormigas[i];
            }
        }
        return mejor;
    }

    /**
     * Actualiza las feromonas: evaporación global + depósito por cada hormiga.
     */
    private void actualizarFeromonas() {
        // Evaporación global
        grafo.evaporarFeromonas(params.getRho());

        // Depósito de feromona por cada hormiga
        for (Hormiga hormiga : hormigas) {
            double contribucion = params.getQ() / hormiga.getDistanciaRuta();
            int[] ruta = hormiga.getRuta();

            for (int i = 0; i < ruta.length - 1; i++) {
                grafo.depositarFeromona(ruta[i], ruta[i + 1], contribucion);
            }
            // Cerrar el ciclo
            grafo.depositarFeromona(ruta[ruta.length - 1], ruta[0], contribucion);
        }
    }

    // ==================== Impresión y Reporte ====================

    /**
     * Imprime los datos de entrada: coordenadas iniciales y matriz de distancias.
     */
    private void imprimirDatosEntrada() {
        int n = grafo.getNumCiudades();
        Ciudad[] ciudades = grafo.getCiudades();

        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║                    DATOS DE ENTRADA (INPUT)                      ║");
        System.out.println("╠══════════════════════════════════════════════════════════════════╣");
        System.out.println("║  Coordenadas iniciales de las ciudades:                         ║");
        System.out.println("╠══════════════════════════════════════════════════════════════════╣");

        for (Ciudad c : ciudades) {
            System.out.printf("║    Ciudad %d:  x = %8.2f,  y = %8.2f                       ║%n",
                              c.getId(), c.getX(), c.getY());
        }

        System.out.println("╠══════════════════════════════════════════════════════════════════╣");
        System.out.println("║  Matriz de distancias euclidianas:                              ║");
        System.out.println("╠══════════════════════════════════════════════════════════════════╣");

        // Encabezado de columnas
        System.out.printf("║  %6s", "");
        for (int j = 0; j < n; j++) {
            System.out.printf("  C%-6d", j);
        }
        System.out.println();

        // Línea separadora
        System.out.printf("║  %6s", "");
        for (int j = 0; j < n; j++) {
            System.out.printf("  %s", "--------");
        }
        System.out.println();

        // Filas de la matriz
        for (int i = 0; i < n; i++) {
            System.out.printf("║  C%-4d", i);
            for (int j = 0; j < n; j++) {
                double d = grafo.getDistancia(i, j);
                if (i == j) {
                    System.out.printf("  %7s", "---");
                } else {
                    System.out.printf("  %7.2f", d);
                }
            }
            System.out.println();
        }

        System.out.println("╠══════════════════════════════════════════════════════════════════╣");
        System.out.printf("║  Feromona inicial en todas las aristas:  %-22.2f ║%n",
                          params.getTauInicial());
        System.out.println("╚══════════════════════════════════════════════════════════════════╝");
    }

    private void imprimirEncabezado() {
        System.out.println();
        System.out.println(params);
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║         DYNAMIC ANT COLONY OPTIMIZATION (DACO)                  ║");
        System.out.println("║         Problema del Viajante Dinámico (DTSP)                    ║");
        System.out.println("╠══════════════════════════════════════════════════════════════════╣");
        System.out.println("║  Iter  │  Mejor Iter   │  Mejor Global  │  Estado               ║");
        System.out.println("╠══════════════════════════════════════════════════════════════════╣");
    }

    private void imprimirProgreso(int iter, double mejorIter, boolean nuevaMejor) {
        String estado = nuevaMejor ? "★ NUEVA MEJOR ★" : "";
        System.out.printf("║  %4d  │  %11.2f  │  %12.2f  │  %-22s║%n",
                          iter, mejorIter, mejorDistanciaGlobal, estado);
    }

    private void imprimirResultados(long tiempoMs) {
        System.out.println("╠══════════════════════════════════════════════════════════════════╣");
        System.out.println("║                      RESULTADOS FINALES                         ║");
        System.out.println("╠══════════════════════════════════════════════════════════════════╣");
        System.out.printf("║  Mejor distancia encontrada:  %-34.4f║%n", mejorDistanciaGlobal);
        System.out.printf("║  Cambios dinámicos aplicados: %-34d║%n", numCambiosDinamicos);
        System.out.printf("║  Tiempo de ejecución:         %-30s ms ║%n", tiempoMs);
        System.out.println("╠══════════════════════════════════════════════════════════════════╣");

        System.out.println("║  Mejor ruta:");
        if (mejorRutaGlobal != null) {
            StringBuilder sb = new StringBuilder("║    ");
            for (int i = 0; i < mejorRutaGlobal.length; i++) {
                if (i > 0) sb.append(" → ");
                sb.append(mejorRutaGlobal[i]);
                if (sb.length() > 60) {
                    System.out.println(sb.toString());
                    sb = new StringBuilder("║    ");
                }
            }
            sb.append(" → ").append(mejorRutaGlobal[0]);
            System.out.println(sb.toString());
        }

        System.out.println("╠══════════════════════════════════════════════════════════════════╣");
        System.out.println("║  Coordenadas finales de las ciudades:");

        Ciudad[] ciudades = grafo.getCiudades();
        for (Ciudad c : ciudades) {
            System.out.printf("║    %s%n", c);
        }

        System.out.println("╚══════════════════════════════════════════════════════════════════╝");

        // Imprimir gráfico ASCII de convergencia
        imprimirGraficoConvergencia();
    }

    /**
     * Imprime un gráfico ASCII que muestra la convergencia del algoritmo.
     */
    private void imprimirGraficoConvergencia() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║              GRÁFICO DE CONVERGENCIA                            ║");
        System.out.println("╠══════════════════════════════════════════════════════════════════╣");

        int anchoGrafico = 50;
        int altoGrafico = 15;
        int totalIter = params.getMaxIteraciones();

        // Encontrar min y max
        double minDist = Double.MAX_VALUE;
        double maxDist = Double.MIN_VALUE;
        for (int i = 0; i < totalIter; i++) {
            if (historialMejorDistancia[i] > 0) {
                minDist = Math.min(minDist, historialMejorDistancia[i]);
                maxDist = Math.max(maxDist, historialMejorDistancia[i]);
            }
        }

        double rango = maxDist - minDist;
        if (rango == 0) rango = 1;

        // Crear gráfico
        char[][] grid = new char[altoGrafico][anchoGrafico];
        for (int r = 0; r < altoGrafico; r++) {
            for (int c = 0; c < anchoGrafico; c++) {
                grid[r][c] = ' ';
            }
        }

        // Plotear puntos
        for (int col = 0; col < anchoGrafico; col++) {
            int iterIdx = (int) ((double) col / anchoGrafico * totalIter);
            if (iterIdx >= totalIter) iterIdx = totalIter - 1;
            double valor = historialMejorDistancia[iterIdx];
            if (valor > 0) {
                int fila = (int) ((1.0 - (valor - minDist) / rango) * (altoGrafico - 1));
                fila = Math.max(0, Math.min(altoGrafico - 1, fila));
                grid[fila][col] = '█';
            }
        }

        // Imprimir gráfico
        for (int r = 0; r < altoGrafico; r++) {
            double valorEje = maxDist - (double) r / (altoGrafico - 1) * rango;
            System.out.printf("║ %8.1f │", valorEje);
            for (int c = 0; c < anchoGrafico; c++) {
                System.out.print(grid[r][c]);
            }
            System.out.println(" ║");
        }

        System.out.printf("║          └");
        for (int c = 0; c < anchoGrafico; c++) System.out.print("─");
        System.out.println(" ║");
        System.out.printf("║           Iter 1%s Iter %d ║%n",
                          " ".repeat(Math.max(0, anchoGrafico - 12 - String.valueOf(totalIter).length())),
                          totalIter);
        System.out.println("╚══════════════════════════════════════════════════════════════════╝");
    }

    // ==================== Getters para resultados ====================

    public int[] getMejorRutaGlobal() { return mejorRutaGlobal; }
    public double getMejorDistanciaGlobal() { return mejorDistanciaGlobal; }
    public double[] getHistorialMejorDistancia() { return historialMejorDistancia; }
    public int getNumCambiosDinamicos() { return numCambiosDinamicos; }
    public Grafo getGrafo() { return grafo; }
}
