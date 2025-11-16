/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : AYUDA CON LAS OPERACIONES DE ACCESO A LOS DATOS RELACIONADOS A LOS CLIENTES EN MARIA DB, ACTUALIZAR, ELIMINAR , CREAR ,  FUNCIONA EL CRUD BASICAMENTE PARA LOS CLIENTES


*/
package Cliente;

import ConexionBD.ConexionBD;
import ConexionBD.DBUtil;

import java.sql.*;
import java.util.*;

public class ClienteDAO {

    public List<Cliente> listar() throws Exception {
        List<Cliente> out = new ArrayList<>();
        String sql = "SELECT id,nombre,telefono,email,direccion,nit FROM cliente ORDER BY id";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(map(rs));
        }
        return out;
    }

    public List<Cliente> buscarPorNombreONit(String filtro) throws Exception {
        List<Cliente> out = new ArrayList<>();
        String sql = "SELECT id,nombre,telefono,email,direccion,nit FROM cliente " +
                     "WHERE nombre LIKE ? OR nit LIKE ? ORDER BY nombre";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            String like = "%"+filtro+"%";
            ps.setString(1, like); ps.setString(2, like);
            try(ResultSet rs=ps.executeQuery()){ while(rs.next()) out.add(map(rs)); }
        }
        return out;
    }

    public Integer guardar(Cliente c) throws Exception {
        String sql = "INSERT INTO cliente(nombre,telefono,email,direccion,nit) VALUES(?,?,?,?,?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,c.getNombre()); ps.setString(2,c.getTelefono());
            ps.setString(3,c.getEmail());  ps.setString(4,c.getDireccion());
            ps.setString(5,c.getNit());
            ps.executeUpdate();
            return DBUtil.getGeneratedId(ps);
        }
    }

    public void actualizar(Cliente c) throws Exception {
        String sql = "UPDATE cliente SET nombre=?,telefono=?,email=?,direccion=?,nit=? WHERE id=?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1,c.getNombre()); ps.setString(2,c.getTelefono());
            ps.setString(3,c.getEmail());  ps.setString(4,c.getDireccion());
            ps.setString(5,c.getNit());    ps.setInt(6,c.getId());
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws Exception {
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM cliente WHERE id=?")) {
            ps.setInt(1,id); ps.executeUpdate();
        }
    }

    private Cliente map(ResultSet rs) throws Exception {
        return new Cliente(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("telefono"),
                rs.getString("email"),
                rs.getString("direccion"),
                rs.getString("nit")
        );
    }
}
