/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : SIRVE PARA ADMINISTRAR LOS REPUESTOS, ACTUA COMO UN CRUD


*/
package Repuesto;

import ConexionBD.ConexionBD;
import ConexionBD.DBUtil;

import java.sql.*;
import java.util.*;

public class RepuestoDAO {
    public List<Repuesto> listar() throws Exception {
        List<Repuesto> out = new ArrayList<>();
        String sql="SELECT id,nombre,precio FROM repuesto ORDER BY id";
        try(Connection cn=ConexionBD.getConexion();
            PreparedStatement ps=cn.prepareStatement(sql);
            ResultSet rs=ps.executeQuery()){
            while(rs.next()) out.add(map(rs));
        }
        return out;
    }
    public Integer guardar(Repuesto r) throws Exception {
        try(Connection cn=ConexionBD.getConexion();
            PreparedStatement ps=cn.prepareStatement("INSERT INTO repuesto(nombre,precio) VALUES(?,?)", Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1,r.getNombre()); ps.setDouble(2,r.getPrecio()); ps.executeUpdate();
            return DBUtil.getGeneratedId(ps);
        }
    }
    public void actualizar(Repuesto r) throws Exception {
        try(Connection cn=ConexionBD.getConexion();
            PreparedStatement ps=cn.prepareStatement("UPDATE repuesto SET nombre=?, precio=? WHERE id=?")){
            ps.setString(1,r.getNombre()); ps.setDouble(2,r.getPrecio()); ps.setInt(3,r.getId()); ps.executeUpdate();
        }
    }
    public void eliminar(int id) throws Exception {
        try(Connection cn=ConexionBD.getConexion();
            PreparedStatement ps=cn.prepareStatement("DELETE FROM repuesto WHERE id=?")){
            ps.setInt(1,id); ps.executeUpdate();
        }
    }
    private Repuesto map(ResultSet rs) throws Exception {
        return new Repuesto(rs.getInt("id"), rs.getString("nombre"), rs.getDouble("precio"));
    }
}
