
package Datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 *
 * @author Jorge Luis
 */
public class BaseDatos {

    
    private static final String URL_LOCAL = "jdbc:mysql://127.0.0.1:3306/restaurante"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Costa_Rica";

    
    public static Connection conectar() {
        try {
            Properties opciones = new Properties();
            opciones.setProperty("user", System.getenv().getOrDefault("RESTAURANTE_DB_USUARIO", "root"));
            opciones.setProperty("password", System.getenv().getOrDefault("RESTAURANTE_DB_CLAVE", ""));
            opciones.setProperty("connectTimeout", "3000");
            opciones.setProperty("socketTimeout", "8000");
            return DriverManager.getConnection(System.getenv().getOrDefault("RESTAURANTE_DB_URL", URL_LOCAL), opciones);
        } catch (SQLException error) {
            throw new IllegalStateException("No se pudo conectar a MySQL. Revisa el servicio y la configuración.", error);
        }
    }
}
