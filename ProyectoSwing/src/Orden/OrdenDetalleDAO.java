/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : DESGLOSA PADA PARTE DE LO QUE ESTA INCLUIDO EN LA ORDEN DE TRABAJO


*/
package Orden;

import ConexionBD.ConexionBD;

import java.sql.*;
import java.util.*;

public class OrdenDetalleDAO {

    // Inserta un renglón de detalle en la orden
    public void insertar(int idOrden, String tipo, int idItem, int cantidad, double precio) throws Exception {
        String sql = "INSERT INTO orden_detalle (id_orden, tipo, id_item, cantidad, precio) VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idOrden);
            ps.setString(2, tipo);            // 'SERVICIO' o 'REPUESTO'
            ps.setInt(3, idItem);
            ps.setInt(4, cantidad);
            ps.setDouble(5, precio);
            ps.executeUpdate();
        }
    }

    // Lista los detalles de una orden y devuelve  con descripción resuelta
    public List<Map<String, Object>> listarPorOrden(int idOrden) throws Exception {
       
        String sql =
                "SELECT d.id, d.tipo, d.id_item, d.cantidad, d.precio, " +
                "       (d.cantidad * d.precio) AS importe, " +
                "       CASE " +
                "           WHEN d.tipo = 'SERVICIO' THEN (SELECT s.nombre FROM servicio s WHERE s.id = d.id_item) " +
                "           ELSE (SELECT r.nombre FROM repuesto r WHERE r.id = d.id_item) " +
                "       END AS descripcion " +
                "FROM orden_detalle d " +
                "WHERE d.id_orden = ? " +
                "ORDER BY d.id ASC";

        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection cn = ConexionBD.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setInt(1, idOrden);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", rs.getInt("id"));
                    m.put("tipo", rs.getString("tipo"));
                    m.put("id_item", rs.getInt("id_item"));
                    m.put("cantidad", rs.getInt("cantidad"));
                    m.put("precio", rs.getDouble("precio"));
                    m.put("importe", rs.getDouble("importe"));
                    m.put("descripcion", rs.getString("descripcion"));
                    list.add(m);
                }
            }
        }
        return list;
    }
}
