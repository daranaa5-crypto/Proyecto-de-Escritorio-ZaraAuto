/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : SE ENCARGA DE CONTROLAR LA INFORMACION DE LOS DISTINTOS TIPOS DE SERVICIOS REALIZADOS , ACTUA TAMBIEN COMO CRUD


*/
package Servicio;

import ConexionBD.ConexionBD;
import ConexionBD.DBUtil;
import java.sql.*;
import java.util.*;

public class ServicioDAO {
    private Servicio map(ResultSet rs) throws Exception {
        Boolean mo = (Boolean) rs.getObject("es_mano_obra");
        return new Servicio(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getDouble("precio"),
                mo != null ? mo : false
        );
    }

    public List<Servicio> listar() throws Exception {
        List<Servicio> out = new ArrayList<>();
        String sql="SELECT id, nombre, precio, es_mano_obra FROM servicio ORDER BY id";
        try(Connection cn=ConexionBD.getConexion();
            PreparedStatement ps=cn.prepareStatement(sql);
            ResultSet rs=ps.executeQuery()){
            while(rs.next()) out.add(map(rs));
        }
        return out;
    }

    public Integer guardar(Servicio s) throws Exception {
        String sql="INSERT INTO servicio(nombre,precio,es_mano_obra) VALUES(?,?,?)";
        try(Connection cn=ConexionBD.getConexion();
            PreparedStatement ps=cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1,s.getNombre());
            ps.setDouble(2,s.getPrecio());
            ps.setBoolean(3, s.getEsManoObra()!=null && s.getEsManoObra());
            ps.executeUpdate();
            return DBUtil.getGeneratedId(ps);
        }
    }

    public void actualizar(Servicio s) throws Exception {
        String sql="UPDATE servicio SET nombre=?, precio=?, es_mano_obra=? WHERE id=?";
        try(Connection cn=ConexionBD.getConexion();
            PreparedStatement ps=cn.prepareStatement(sql)){
            ps.setString(1,s.getNombre());
            ps.setDouble(2,s.getPrecio());
            ps.setBoolean(3, s.getEsManoObra()!=null && s.getEsManoObra());
            ps.setInt(4,s.getId());
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws Exception {
        try(Connection cn=ConexionBD.getConexion();
            PreparedStatement ps=cn.prepareStatement("DELETE FROM servicio WHERE id=?")){
            ps.setInt(1,id); ps.executeUpdate();
        }
    }
}
