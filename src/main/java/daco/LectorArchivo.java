package daco;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lee la configuración del algoritmo DACO desde un archivo de texto.
 *
 * Formato del archivo:
 * - Líneas con '#' son comentarios (se ignoran)
 * - Líneas vacías se ignoran
 * - Parámetros: clave=valor  (ej: alpha=1.0)
 * - Ciudades:   ciudad,x,y   (ej: ciudad,72.76,68.32)
 */
public class LectorArchivo {

    /**
     * Lee un archivo de configuración y retorna los parámetros y ciudades.
     *
     * @param rutaArchivo ruta al archivo .txt
     * @return un objeto DatosEntrada con los parámetros y ciudades leídos
     * @throws IOException si hay error al leer el archivo
     */
    public static DatosEntrada leer(String rutaArchivo) throws IOException {
        Parametros params = new Parametros();
        List<double[]> coordenadas = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(rutaArchivo))) {
            String linea;
            int numLinea = 0;

            while ((linea = br.readLine()) != null) {
                numLinea++;
                linea = linea.trim();

                // Ignorar comentarios y líneas vacías
                if (linea.isEmpty() || linea.startsWith("#")) {
                    continue;
                }

                // ¿Es una ciudad?
                if (linea.toLowerCase().startsWith("ciudad")) {
                    String[] partes = linea.split(",");
                    if (partes.length != 3) {
                        throw new IOException(
                            "Error en linea " + numLinea + ": formato de ciudad invalido. "
                            + "Esperado: ciudad,x,y  Encontrado: " + linea);
                    }
                    try {
                        double x = Double.parseDouble(partes[1].trim());
                        double y = Double.parseDouble(partes[2].trim());
                        coordenadas.add(new double[]{x, y});
                    } catch (NumberFormatException e) {
                        throw new IOException(
                            "Error en linea " + numLinea + ": coordenadas no numericas: " + linea);
                    }
                }
                // ¿Es un parámetro?
                else if (linea.contains("=")) {
                    String[] partes = linea.split("=", 2);
                    String clave = partes[0].trim().toLowerCase();
                    String valor = partes[1].trim();

                    try {
                        switch (clave) {
                            case "numhormigas":
                                params.setNumHormigas(Integer.parseInt(valor));
                                break;
                            case "alpha":
                                params.setAlpha(Double.parseDouble(valor));
                                break;
                            case "beta":
                                params.setBeta(Double.parseDouble(valor));
                                break;
                            case "rho":
                                params.setRho(Double.parseDouble(valor));
                                break;
                            case "q":
                                params.setQ(Double.parseDouble(valor));
                                break;
                            case "tauinicial":
                                params.setTauInicial(Double.parseDouble(valor));
                                break;
                            case "maxiteraciones":
                                params.setMaxIteraciones(Integer.parseInt(valor));
                                break;
                            case "psi":
                                params.setPsi(Double.parseDouble(valor));
                                break;
                            case "frecuenciacambio":
                                params.setFrecuenciaCambio(Integer.parseInt(valor));
                                break;
                            case "magnitudcambio":
                                params.setMagnitudCambio(Double.parseDouble(valor));
                                break;
                            case "semilla":
                                params.setSemilla(Long.parseLong(valor));
                                break;
                            default:
                                System.out.println("  ADVERTENCIA: parametro desconocido '" + clave
                                                   + "' en linea " + numLinea + " (se ignora)");
                        }
                    } catch (NumberFormatException e) {
                        throw new IOException(
                            "Error en linea " + numLinea + ": valor no valido para '"
                            + clave + "': " + valor);
                    }
                } else {
                    System.out.println("  ADVERTENCIA: linea " + numLinea
                                       + " no reconocida (se ignora): " + linea);
                }
            }
        }

        if (coordenadas.isEmpty()) {
            throw new IOException("El archivo no contiene ciudades. "
                + "Agrega lineas con formato: ciudad,x,y");
        }

        // Construir arreglo de ciudades
        Ciudad[] ciudades = new Ciudad[coordenadas.size()];
        for (int i = 0; i < coordenadas.size(); i++) {
            ciudades[i] = new Ciudad(i, coordenadas.get(i)[0], coordenadas.get(i)[1]);
        }

        // Actualizar numCiudades según las ciudades leídas
        params.setNumCiudades(ciudades.length);

        return new DatosEntrada(params, ciudades);
    }

    /**
     * Contenedor para los datos leídos del archivo.
     */
    public static class DatosEntrada {
        private final Parametros parametros;
        private final Ciudad[] ciudades;

        public DatosEntrada(Parametros parametros, Ciudad[] ciudades) {
            this.parametros = parametros;
            this.ciudades = ciudades;
        }

        public Parametros getParametros() { return parametros; }
        public Ciudad[] getCiudades() { return ciudades; }
    }
}
