/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : SE ENCARGA DE ESTABLECER LA CONEXION ENTRE EL SISTEMA Y LA BASE DE DATOS MARIA DB


*/
package ConexionBD;


import java.sql.Connection;
import java.sql.DriverManager;

public class ConexionBD {

    //conexion a maria db
    private static final String URL  = "jdbc:mariadb://localhost:3306/taller?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "1991";

    public static Connection getConexion() throws Exception {
        // Carga explícita del driver de MariaDB
        Class.forName("org.mariadb.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
