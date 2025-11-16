/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : CENTRALIZA LA LOGICA DEL NEGOCIO ASOCIADA A LA CREACION , SEGUIMIENTO Y CIERRE DE ORDENES


*/
package Orden;

import ConexionBD.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OrdenDAO {

    // Crea una orden y retorna el ID generado
    public Integer crear(Orden o) throws Exception {
        String sql = "INSERT INTO orden (fecha, id_vehiculo, observaciones) VALUES (NOW(), ?, ?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, o.getIdVehiculo());
            ps.setString(2, o.getObservaciones());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return null;
    }

    // MARCA LA ORDEN COMO CERRADA 
    // Si la columna no existe, NO PASA NADA.
    public void cerrarOrden(int id) throws Exception {
        String sql = "UPDATE orden SET estado = 'CERRADA' WHERE id = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException ex) {
            // Si la columna 'estado' no existe, lo ignoramos
            // (tu ReportUtil ya asume 'ABIERTA' si no hay estado)
            if (!ex.getMessage().toLowerCase().contains("unknown column")) {
                throw ex;
            }
        }
    }

    // Obtiene una orden por ID (solo los campos básicos)
    public Orden obtenerPorId(int id) throws Exception {
        String sql = "SELECT id, fecha, id_vehiculo, observaciones FROM orden WHERE id = ?";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Orden o = new Orden();
                    o.setId(rs.getInt("id"));
                    o.setFecha(rs.getTimestamp("fecha"));
                    o.setIdVehiculo(rs.getInt("id_vehiculo"));
                    o.setObservaciones(rs.getString("observaciones"));
                    return o;
                }
            }
        }
        return null;
    }

    // Lista todas las órdenes con datos clave (para "Ver órdenes")
    public List<Map<String, Object>> listarTodas() throws Exception {
        // estado puede no existir; usamos COALESCE con alias si existe.
        // Hacemos un intento seguro: si falla por columna desconocida, reintentamos sin estado.
        String sqlConEstado =
                "SELECT o.id, o.fecha, o.estado, c.nombre AS cliente, v.placa " +
                "FROM orden o " +
                "JOIN vehiculo v ON o.id_vehiculo = v.id " +
                "JOIN cliente  c ON v.id_cliente = c.id " +
                "ORDER BY o.id DESC";
        String sqlSinEstado =
                "SELECT o.id, o.fecha, '' AS estado, c.nombre AS cliente, v.placa " +
                "FROM orden o " +
                "JOIN vehiculo v ON o.id_vehiculo = v.id " +
                "JOIN cliente  c ON v.id_cliente = c.id " +
                "ORDER BY o.id DESC";

        List<Map<String, Object>> out = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sqlConEstado)) {

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", rs.getInt("id"));
                    m.put("fecha", rs.getTimestamp("fecha"));
                    String est = rs.getString("estado");
                    m.put("estado", (est == null || est.isBlank()) ? "ABIERTA" : est);
                    m.put("cliente", rs.getString("cliente"));
                    m.put("placa", rs.getString("placa"));
                    out.add(m);
                }
            }
            return out;

        } catch (SQLException ex) {
            // Si falló porque no existe 'estado', reintentamos sin esa columna
            if (!ex.getMessage().toLowerCase().contains("unknown column")) throw ex;

            try (Connection cn = ConexionBD.getConexion();
                 PreparedStatement ps2 = cn.prepareStatement(sqlSinEstado);
                 ResultSet rs = ps2.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", rs.getInt("id"));
                    m.put("fecha", rs.getTimestamp("fecha"));
                    m.put("estado", "ABIERTA");
                    m.put("cliente", rs.getString("cliente"));
                    m.put("placa", rs.getString("placa"));
                    out.add(m);
                }
            }
            return out;
        }
    }
}
