package daco;

import java.util.Random;

/**
 * Representa el grafo del TSP dinámico.
 * Contiene las ciudades, la matriz de distancias y la matriz de feromonas.
 * Gestiona los cambios dinámicos en el entorno (desplazamiento de ciudades)
 * y el suavizado de feromonas cuando ocurre un cambio.
 */
public class Grafo {

    private final Ciudad[] ciudades;
    private final int numCiudades;
    private double[][] distancias;
    private double[][] feromonas;
    private final Random random;

    public Grafo(Ciudad[] ciudades, double tauInicial, Random random) {
        this.ciudades = ciudades;
        this.numCiudades = ciudades.length;
        this.random = random;
        this.distancias = new double[numCiudades][numCiudades];
        this.feromonas = new double[numCiudades][numCiudades];

        calcularMatrizDistancias();
        inicializarFeromonas(tauInicial);
    }

    /**
     * Calcula la matriz de distancias euclidianas entre todas las ciudades.
     * La diagonal se establece en infinito para evitar que una hormiga
     * se quede en la misma ciudad.
     */
    public void calcularMatrizDistancias() {
        for (int i = 0; i < numCiudades; i++) {
            for (int j = 0; j < numCiudades; j++) {
                if (i != j) {
                    distancias[i][j] = ciudades[i].distanciaA(ciudades[j]);
                } else {
                    distancias[i][j] = Double.MAX_VALUE;
                }
            }
        }
    }

    /**
     * Inicializa todas las feromonas al valor tauInicial.
     */
    private void inicializarFeromonas(double tauInicial) {
        for (int i = 0; i < numCiudades; i++) {
            for (int j = 0; j < numCiudades; j++) {
                feromonas[i][j] = tauInicial;
            }
        }
    }

    /**
     * Aplica un cambio dinámico al entorno: desplaza aleatoriamente
     * un subconjunto de ciudades.
     *
     * @param magnitud la magnitud máxima del desplazamiento en cada eje
     */
    public void aplicarCambioDinamico(double magnitud) {
        int numAfectadas = 1 + random.nextInt(Math.max(1, numCiudades / 3));

        System.out.println("  ╔══════════════════════════════════════════════════╗");
        System.out.println("  ║         ⚡ CAMBIO DINÁMICO DETECTADO ⚡          ║");
        System.out.printf("  ║  Ciudades afectadas: %-27d║%n", numAfectadas);
        System.out.println("  ╚══════════════════════════════════════════════════╝");

        for (int i = 0; i < numAfectadas; i++) {
            int ciudadIdx = random.nextInt(numCiudades);
            double dx = (random.nextDouble() * 2 - 1) * magnitud;
            double dy = (random.nextDouble() * 2 - 1) * magnitud;
            ciudades[ciudadIdx].desplazar(dx, dy);
        }

        // Recalcular distancias después del cambio
        calcularMatrizDistancias();
    }

    /**
     * Aplica suavizado de feromona (pheromone smoothing).
     * Acerca todas las feromonas hacia el promedio, ayudando a la
     * colonia a adaptarse al nuevo entorno sin perder toda la información.
     *
     * @param psi parámetro de suavizado (0 < psi < 1)
     */
    public void suavizarFeromonas(double psi) {
        double tauPromedio = calcularPromedioFeromona();
        for (int i = 0; i < numCiudades; i++) {
            for (int j = 0; j < numCiudades; j++) {
                feromonas[i][j] = feromonas[i][j] + psi * (tauPromedio - feromonas[i][j]);
            }
        }
    }

    /**
     * Calcula el promedio de feromona en todas las aristas.
     */
    private double calcularPromedioFeromona() {
        double suma = 0;
        int count = 0;
        for (int i = 0; i < numCiudades; i++) {
            for (int j = 0; j < numCiudades; j++) {
                if (i != j) {
                    suma += feromonas[i][j];
                    count++;
                }
            }
        }
        return count > 0 ? suma / count : 0;
    }

    /**
     * Evaporación global de feromonas.
     *
     * @param rho tasa de evaporación
     */
    public void evaporarFeromonas(double rho) {
        for (int i = 0; i < numCiudades; i++) {
            for (int j = 0; j < numCiudades; j++) {
                feromonas[i][j] *= (1 - rho);
            }
        }
    }

    /**
     * Deposita feromona en una arista (simétrica).
     */
    public void depositarFeromona(int i, int j, double cantidad) {
        feromonas[i][j] += cantidad;
        feromonas[j][i] += cantidad;
    }

    /**
     * Calcula la distancia total de una ruta (ciclo completo).
     */
    public double calcularDistanciaRuta(int[] ruta) {
        double total = 0;
        for (int i = 0; i < ruta.length - 1; i++) {
            total += distancias[ruta[i]][ruta[i + 1]];
        }
        // Cerrar el ciclo
        total += distancias[ruta[ruta.length - 1]][ruta[0]];
        return total;
    }

    // ==================== Getters ====================

    public int getNumCiudades() {
        return numCiudades;
    }

    public double getDistancia(int i, int j) {
        return distancias[i][j];
    }

    public double getFeromona(int i, int j) {
        return feromonas[i][j];
    }

    public Ciudad getCiudad(int idx) {
        return ciudades[idx];
    }

    public Ciudad[] getCiudades() {
        return ciudades;
    }
}
