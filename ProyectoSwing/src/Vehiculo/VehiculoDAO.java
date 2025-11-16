/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : MANIPULA LA INFORMACION DE LOS VEHICULOS EN MARIA DB,  ES EL CRUD PARA VEHICULOS

*/
package Vehiculo;

import ConexionBD.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO {

    // ====== CREATE ======
    /** Inserta un vehículo y retorna el ID generado. */
    public Integer guardar(Vehiculo v) throws Exception {
        String sql = "INSERT INTO vehiculo (placa, marca, modelo, anio, id_cliente) VALUES (?,?,?,?,?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            if (v.getAnio() == null) ps.setNull(4, Types.INTEGER); else ps.setInt(4, v.getAnio());
            if (v.getIdCliente() == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, v.getIdCliente());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return null;
    }

    // LEER
    /*MUESTRA TODOS LOS VEHICULOS */
    public List<Vehiculo> listar() throws Exception {
        String sql = "SELECT id, placa, marca, modelo, anio, id_cliente FROM vehiculo ORDER BY id DESC";
        List<Vehiculo> list = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Muestra los vehículos pertenecientes a un cliente. */
    public List<Vehiculo> listarPorCliente(int idCliente) throws Exception {
        String sql = "SELECT id, placa, marca, modelo, anio, id_cliente FROM vehiculo " +
                     "WHERE id_cliente = ? ORDER BY id DESC";
        List<Vehiculo> list = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    /** Obtiene el id_cliente dueño de un vehículo. */
    public int obtenerIdClientePorVehiculo(int idVehiculo) throws Exception {
        String sql = "SELECT id_cliente FROM vehiculo WHERE id = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idVehiculo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    /** Obtiene un vehículo por ID. (opcional) */
    public Vehiculo obtenerPorId(int id) throws Exception {
        String sql = "SELECT id, placa, marca, modelo, anio, id_cliente FROM vehiculo WHERE id = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    // actualiza el vehiculo
    public void actualizar(Vehiculo v) throws Exception {
        String sql = "UPDATE vehiculo SET placa=?, marca=?, modelo=?, anio=?, id_cliente=? WHERE id=?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            if (v.getAnio() == null) ps.setNull(4, Types.INTEGER); else ps.setInt(4, v.getAnio());
            if (v.getIdCliente() == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, v.getIdCliente());
            ps.setInt(6, v.getId());
            ps.executeUpdate();
        }
    }

    //borra el vehiculo
    public void eliminar(int id) throws Exception {
        String sql = "DELETE FROM vehiculo WHERE id = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // busca el vehiculo del cliente
    private Vehiculo mapRow(ResultSet rs) throws Exception {
        Vehiculo v = new Vehiculo();
        v.setId(rs.getInt("id"));
        v.setPlaca(rs.getString("placa"));
        v.setMarca(rs.getString("marca"));
        v.setModelo(rs.getString("modelo"));
        int anio = rs.getInt("anio");
        v.setAnio(rs.wasNull() ? null : anio);
        int idCli = rs.getInt("id_cliente");
        v.setIdCliente(rs.wasNull() ? null : idCli);
        return v;
    }
}
