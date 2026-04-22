package daco;

/**
 * Encapsula todos los parámetros configurables del algoritmo DACO.
 */
public class Parametros {

    // ===== Parámetros del ACO =====
    private int numCiudades = 20;
    private int numHormigas = 30;
    private double alpha = 1.0; // peso de la feromona
    private double beta = 3.0; // peso de la heurística (visibilidad)
    private double rho = 0.1; // tasa de evaporación (0 < rho < 1)
    private double Q = 100.0; // constante de depósito de feromona
    private double tauInicial = 1.0; // nivel inicial de feromona
    private int maxIteraciones = 200;

    // ===== Parámetros del entorno dinámico =====
    private double psi = 0.3; // parámetro de suavizado de feromona
    private int frecuenciaCambio = 50; // cada cuántas iteraciones ocurre un cambio
    private double magnitudCambio = 15.0; // magnitud del desplazamiento aleatorio

    // ===== Parámetros del espacio =====
    private double anchoMapa = 200.0; // ancho del espacio de coordenadas
    private double altoMapa = 200.0; // alto del espacio de coordenadas

    // ===== Semilla aleatoria =====
    private long semilla = 50;

    // ======================== Builder-style setters ========================

    public Parametros setNumCiudades(int numCiudades) {
        this.numCiudades = numCiudades;
        return this;
    }

    public Parametros setNumHormigas(int numHormigas) {
        this.numHormigas = numHormigas;
        return this;
    }

    public Parametros setAlpha(double alpha) {
        this.alpha = alpha;
        return this;
    }

    public Parametros setBeta(double beta) {
        this.beta = beta;
        return this;
    }

    public Parametros setRho(double rho) {
        this.rho = rho;
        return this;
    }

    public Parametros setQ(double Q) {
        this.Q = Q;
        return this;
    }

    public Parametros setTauInicial(double tauInicial) {
        this.tauInicial = tauInicial;
        return this;
    }

    public Parametros setMaxIteraciones(int maxIteraciones) {
        this.maxIteraciones = maxIteraciones;
        return this;
    }

    public Parametros setPsi(double psi) {
        this.psi = psi;
        return this;
    }

    public Parametros setFrecuenciaCambio(int frecuenciaCambio) {
        this.frecuenciaCambio = frecuenciaCambio;
        return this;
    }

    public Parametros setMagnitudCambio(double magnitudCambio) {
        this.magnitudCambio = magnitudCambio;
        return this;
    }

    public Parametros setAnchoMapa(double anchoMapa) {
        this.anchoMapa = anchoMapa;
        return this;
    }

    public Parametros setAltoMapa(double altoMapa) {
        this.altoMapa = altoMapa;
        return this;
    }

    public Parametros setSemilla(long semilla) {
        this.semilla = semilla;
        return this;
    }

    // ======================== Getters ========================

    public int getNumCiudades() {
        return numCiudades;
    }

    public int getNumHormigas() {
        return numHormigas;
    }

    public double getAlpha() {
        return alpha;
    }

    public double getBeta() {
        return beta;
    }

    public double getRho() {
        return rho;
    }

    public double getQ() {
        return Q;
    }

    public double getTauInicial() {
        return tauInicial;
    }

    public int getMaxIteraciones() {
        return maxIteraciones;
    }

    public double getPsi() {
        return psi;
    }

    public int getFrecuenciaCambio() {
        return frecuenciaCambio;
    }

    public double getMagnitudCambio() {
        return magnitudCambio;
    }

    public double getAnchoMapa() {
        return anchoMapa;
    }

    public double getAltoMapa() {
        return altoMapa;
    }

    public long getSemilla() {
        return semilla;
    }

    @Override
    public String toString() {
        return String.format(
                "╔══════════════════════════════════════════════════╗%n" +
                        "║          PARÁMETROS DEL ALGORITMO DACO          ║%n" +
                        "╠══════════════════════════════════════════════════╣%n" +
                        "║  Ciudades:            %-26d║%n" +
                        "║  Hormigas:            %-26d║%n" +
                        "║  Alpha (feromona):    %-26.2f║%n" +
                        "║  Beta (visibilidad):  %-26.2f║%n" +
                        "║  Rho (evaporación):   %-26.2f║%n" +
                        "║  Q (depósito):        %-26.2f║%n" +
                        "║  Tau inicial:         %-26.2f║%n" +
                        "║  Max iteraciones:     %-26d║%n" +
                        "╠══════════════════════════════════════════════════╣%n" +
                        "║  Psi (suavizado):     %-26.2f║%n" +
                        "║  Frecuencia cambio:   %-26d║%n" +
                        "║  Magnitud cambio:     %-26.2f║%n" +
                        "╠══════════════════════════════════════════════════╣%n" +
                        "║  Mapa:                %-6.0f x %-18.0f║%n" +
                        "║  Semilla aleatoria:   %-26d║%n" +
                        "╚══════════════════════════════════════════════════╝",
                numCiudades, numHormigas, alpha, beta, rho, Q, tauInicial,
                maxIteraciones, psi, frecuenciaCambio, magnitudCambio,
                anchoMapa, altoMapa, semilla);
    }
}
