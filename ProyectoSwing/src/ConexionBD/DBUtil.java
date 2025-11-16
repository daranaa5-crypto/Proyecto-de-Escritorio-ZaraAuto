/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : GESTIONA LAS CONEXIONES Y LOS CIERRES SEGUROS DE MARIA DB


*/
package ConexionBD;

import java.sql.*;

public class DBUtil {
    public static void closeQuietly(AutoCloseable c){
        if(c!=null) try{ c.close(); }catch(Exception ignore){}
    }
    public static Integer getGeneratedId(PreparedStatement ps) throws Exception {
        try(ResultSet rs=ps.getGeneratedKeys()){
            return rs.next()? rs.getInt(1) : null;
        }
    }
}
