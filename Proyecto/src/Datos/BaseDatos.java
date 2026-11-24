
package Datos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author Jorge Luis
 */
public class BaseDatos {

    
    private static final String URL = "jdbc:mysql://localhost:3306/restaurante"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Costa_Rica";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    
    public static Connection conectar() {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            System.out.println("No se pudo conectar a la base de datos: " + e.getMessage());
            return null;
        }
    }
}
