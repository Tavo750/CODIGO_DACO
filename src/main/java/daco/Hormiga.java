package daco;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Representa una hormiga en la colonia.
 * Cada hormiga construye una solución (ruta) recorriendo todas las ciudades
 * usando la regla de transición probabilística basada en feromonas y
 * heurística de visibilidad.
 */
public class Hormiga {

    private final int id;
    private final Grafo grafo;
    private final double alpha; // peso de la feromona
    private final double beta;  // peso de la heurística (visibilidad)
    private final Random random;

    private int[] ruta;
    private boolean[] visitadas;
    private double distanciaRuta;

    public Hormiga(int id, Grafo grafo, double alpha, double beta, Random random) {
        this.id = id;
        this.grafo = grafo;
        this.alpha = alpha;
        this.beta = beta;
        this.random = random;
    }

    /**
     * Construye una solución completa recorriendo todas las ciudades.
     * Implementa la selección por ruleta basada en la regla de transición:
     *
     * P(i→j) = [τ(i,j)]^α · [η(i,j)]^β / Σ [τ(i,k)]^α · [η(i,k)]^β
     *
     * donde η(i,j) = 1 / distancia(i,j)
     */
    public void construirSolucion() {
        int n = grafo.getNumCiudades();
        ruta = new int[n];
        visitadas = new boolean[n];

        // Ciudad inicial aleatoria
        int ciudadInicial = random.nextInt(n);
        ruta[0] = ciudadInicial;
        visitadas[ciudadInicial] = true;

        for (int paso = 1; paso < n; paso++) {
            int ciudadActual = ruta[paso - 1];
            int siguiente = seleccionarSiguienteCiudad(ciudadActual);
            ruta[paso] = siguiente;
            visitadas[siguiente] = true;
        }

        // Calcular la distancia total de la ruta (ciclo)
        distanciaRuta = grafo.calcularDistanciaRuta(ruta);
    }

    /**
     * Selecciona la siguiente ciudad usando la regla de transición probabilística
     * (selección por ruleta).
     */
    private int seleccionarSiguienteCiudad(int ciudadActual) {
        int n = grafo.getNumCiudades();

        // Recopilar las ciudades no visitadas y calcular los numeradores
        List<Integer> candidatas = new ArrayList<>();
        List<Double> numeradores = new ArrayList<>();
        double sumaNumeradores = 0;

        for (int j = 0; j < n; j++) {
            if (!visitadas[j]) {
                double distancia = grafo.getDistancia(ciudadActual, j);
                if (distancia <= 0 || distancia == Double.MAX_VALUE) {
                    continue; // Evitar divisiones problemáticas
                }

                double tau = grafo.getFeromona(ciudadActual, j);
                double eta = 1.0 / distancia; // visibilidad

                double valor = Math.pow(tau, alpha) * Math.pow(eta, beta);
                candidatas.add(j);
                numeradores.add(valor);
                sumaNumeradores += valor;
            }
        }

        // Si no hay candidatas válidas (no debería pasar), elegir aleatoriamente
        if (candidatas.isEmpty()) {
            for (int j = 0; j < n; j++) {
                if (!visitadas[j]) {
                    return j;
                }
            }
        }

        // Selección por ruleta
        double r = random.nextDouble();
        double acumulado = 0;

        for (int i = 0; i < candidatas.size(); i++) {
            double probabilidad = numeradores.get(i) / sumaNumeradores;
            acumulado += probabilidad;
            if (r <= acumulado) {
                return candidatas.get(i);
            }
        }

        // Fallback: devolver la última candidata
        return candidatas.get(candidatas.size() - 1);
    }

    // ==================== Getters ====================

    public int getId() {
        return id;
    }

    public int[] getRuta() {
        return ruta;
    }

    public double getDistanciaRuta() {
        return distanciaRuta;
    }

    /**
     * Retorna una representación legible de la ruta.
     */
    public String rutaToString() {
        if (ruta == null) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < ruta.length; i++) {
            if (i > 0) sb.append(" → ");
            sb.append(ruta[i]);
        }
        sb.append(" → ").append(ruta[0]).append("]");
        return sb.toString();
    }
}
