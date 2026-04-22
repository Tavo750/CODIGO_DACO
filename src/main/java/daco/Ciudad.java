package daco;

/**
 * Representa una ciudad en el problema del viajante (TSP).
 * Cada ciudad tiene un identificador, coordenadas (x, y) y puede
 * ser desplazada dinámicamente durante la ejecución del algoritmo.
 */
public class Ciudad {

    private final int id;
    private double x;
    private double y;

    public Ciudad(int id, double x, double y) {
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public int getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    /**
     * Calcula la distancia euclidiana hacia otra ciudad.
     */
    public double distanciaA(Ciudad otra) {
        double dx = this.x - otra.x;
        double dy = this.y - otra.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Desplaza la ciudad por un delta (dx, dy).
     */
    public void desplazar(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }

    @Override
    public String toString() {
        return String.format("Ciudad[%d](%.2f, %.2f)", id, x, y);
    }
}
