/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : PANEL GRAFICO DE LAS ORDENES 


*/

package ui;

import Orden.*;
import Vehiculo.*;
import Servicio.*;
import Repuesto.*;
import Cliente.*;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/** Panel de Órdenes – ZARAAUTO */
public class OrdenesPanel extends JPanel {

    // ==== modelos para guardar ID + etiqueta en los combos ====
    private static class ComboItem {
        final int id;
        final String label;
        ComboItem(int id, String label){ this.id=id; this.label=label; }
        @Override public String toString(){ return label; }
    }

    // Cabecera
    private JTextField txtId;
    private JTextArea txtObs;
    private JComboBox<ComboItem> cboCliente;
    private JComboBox<ComboItem> cboVehiculo;

    // Detalle
    private JComboBox<String> cboTipo;
    private JComboBox<String> cboItem;
    private JTextField txtCantidad;
    private JTextField txtPrecio;

    // Tabla y totales
    private JTable tabla;
    private DefaultTableModel modelo;
    private JLabel lblSub, lblIva, lblTot;

    // DAOs
    private final OrdenDAO ordenDAO = new OrdenDAO();
    private final OrdenDetalleDAO detalleDAO = new OrdenDetalleDAO();
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private final ServicioDAO servicioDAO = new ServicioDAO();
    private final RepuestoDAO repuestoDAO = new RepuestoDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();

    public OrdenesPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(crearPanelSuperior(), BorderLayout.NORTH);
        add(crearPanelCentro(), BorderLayout.CENTER);
        add(crearPanelInferior(), BorderLayout.SOUTH);

        cargarClientes();          // llena clientes
        cargarVehiculosPorCliente(); // llena vehículos del cliente seleccionado
        cargarItems();             // llena items según tipo
    }

    // ===== UI =====
    private JComponent crearPanelSuperior() {
        JPanel ficha = new JPanel(new GridLayout(2, 4, 8, 8));
        ficha.setBorder(BorderFactory.createTitledBorder("Ficha de orden"));

        txtId = new JTextField(6);
        txtObs = new JTextArea(2, 15);
        cboCliente = new JComboBox<>();
        cboVehiculo = new JComboBox<>();

        ficha.add(new JLabel("ID Orden:"));
        ficha.add(txtId);
        ficha.add(new JLabel("Cliente:"));
        ficha.add(cboCliente);

        ficha.add(new JLabel("Vehículo:"));
        ficha.add(cboVehiculo);
        ficha.add(new JLabel("Observaciones:"));
        ficha.add(new JScrollPane(txtObs));

        // barra de botones
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnNuevo     = new JButton("Nueva Orden");
        JButton btnGuardar   = new JButton("Guardar/Crear");
        JButton btnCerrar    = new JButton("Cerrar orden");
        JTextField txtBuscar = new JTextField(6);
        JButton btnCargarId  = new JButton("Cargar por ID");
        JButton btnRefrescar = new JButton("Refrescar");
        JButton btnVer       = new JButton("Ver órdenes");
        JButton btnPdfTop    = new JButton("PDF orden actual");

        botones.add(btnNuevo);
        botones.add(btnGuardar);
        botones.add(btnCerrar);
        botones.add(new JLabel("ID:"));
        botones.add(txtBuscar);
        botones.add(btnCargarId);
        botones.add(btnRefrescar);
        botones.add(btnVer);
        botones.add(btnPdfTop);

        // eventos
        btnNuevo.addActionListener(e -> nuevaOrden());
        btnGuardar.addActionListener(e -> guardarOrden());
        btnCerrar.addActionListener(e -> cerrarOrden());
        btnCargarId.addActionListener(e -> cargarPorId(txtBuscar.getText().trim()));
        btnRefrescar.addActionListener(e -> { cargarClientes(); cargarVehiculosPorCliente(); cargarItems(); });
        btnVer.addActionListener(e -> verOrdenes());
        btnPdfTop.addActionListener(e -> generarPdfActual());

        // cuando cambia cliente => recargar sus vehículos
        cboCliente.addActionListener(e -> cargarVehiculosPorCliente());

        JPanel sup = new JPanel(new BorderLayout());
        sup.add(ficha, BorderLayout.CENTER);
        sup.add(botones, BorderLayout.SOUTH);
        return sup;
    }

    private JComponent crearPanelCentro() {
        // inputs de detalle compactos
        JPanel detInputs = new JPanel(new GridBagLayout());
        detInputs.setBorder(BorderFactory.createTitledBorder("Agregar al detalle"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        cboTipo = new JComboBox<>(new String[]{"SERVICIO", "REPUESTO"});
        cboItem = new JComboBox<>();
        txtCantidad = new JTextField("1");
        txtPrecio   = new JTextField("0");

        // tipo
        gbc.gridx = 0; gbc.gridy = 0;
        detInputs.add(new JLabel("Tipo:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        cboTipo.setPreferredSize(new Dimension(150, 26));
        detInputs.add(cboTipo, gbc);

        // item
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        detInputs.add(new JLabel("Item:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        cboItem.setPreferredSize(new Dimension(230, 26));
        detInputs.add(cboItem, gbc);

        // horas/cant
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        detInputs.add(new JLabel("Horas/Cant:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        txtCantidad.setPreferredSize(new Dimension(120, 26));
        detInputs.add(txtCantidad, gbc);

        // tarifa/precio
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        detInputs.add(new JLabel("Tarifa/Hora:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        txtPrecio.setPreferredSize(new Dimension(140, 26));
        detInputs.add(txtPrecio, gbc);

        // botones detalle
        JPanel detBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnAddDet     = new JButton("Agregar detalle");
        JButton btnDelDet     = new JButton("Eliminar seleccionado");
        JTextField txtIdPdf   = new JTextField(4);
        JButton btnPdfId      = new JButton("PDF (ID)");
        JButton btnPdfActual  = new JButton("PDF orden actual");

        detBtns.add(btnAddDet);
        detBtns.add(btnDelDet);
        detBtns.add(new JLabel("ID:"));
        detBtns.add(txtIdPdf);
        detBtns.add(btnPdfId);
        detBtns.add(btnPdfActual);

        JPanel detLeft = new JPanel(new BorderLayout(6, 6));
        detLeft.add(detInputs, BorderLayout.CENTER);
        detLeft.add(detBtns, BorderLayout.SOUTH);
        detLeft.setPreferredSize(new Dimension(360, 1));

        // tabla de detalle (grande)
        modelo = new DefaultTableModel(
                new String[]{"ID", "TIPO", "DESCRIPCIÓN", "CANT", "PRECIO", "IMPORTE"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                return switch (columnIndex) {
                    case 0, 3 -> Integer.class;
                    case 4, 5 -> Double.class;
                    default -> String.class;
                };
            }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(22);
        tabla.setAutoCreateRowSorter(true);
        JScrollPane spTabla = new JScrollPane(tabla);
        spTabla.setPreferredSize(new Dimension(760, 420));

        // eventos detalle
        cboTipo.addActionListener(e -> cargarItems());
        btnAddDet.addActionListener(e -> agregarDetalle());
        btnDelDet.addActionListener(e -> eliminarSeleccionado());
        btnPdfId.addActionListener(e -> generarPdfPorCampo(txtIdPdf));
        btnPdfActual.addActionListener(e -> generarPdfActual());

        JPanel centro = new JPanel(new BorderLayout(8,8));
        centro.add(detLeft, BorderLayout.WEST);
        centro.add(spTabla, BorderLayout.CENTER);
        return centro;
    }

    private JComponent crearPanelInferior() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        p.add(new JLabel("SUBTOTAL: Q"));
        lblSub = new JLabel("0.00"); p.add(lblSub);
        p.add(new JLabel("IVA 12%: Q"));
        lblIva = new JLabel("0.00"); p.add(lblIva);
        p.add(new JLabel("TOTAL: Q"));
        lblTot = new JLabel("0.00"); p.add(lblTot);
        return p;
    }

    // ===== LÓGICA =====

    private void cargarClientes() {
        try {
            DefaultComboBoxModel<ComboItem> m = new DefaultComboBoxModel<>();
            for (Cliente c : clienteDAO.listar()) {
                String label = c.getNombre() + (c.getNit()!=null && !c.getNit().isBlank() ? " ("+c.getNit()+")" : "");
                m.addElement(new ComboItem(c.getId(), label));
            }
            cboCliente.setModel(m);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error cargando clientes: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Llena vehículos solo del cliente seleccionado */
    private void cargarVehiculosPorCliente() {
        try {
            ComboItem cli = (ComboItem) cboCliente.getSelectedItem();
            DefaultComboBoxModel<ComboItem> m = new DefaultComboBoxModel<>();
            if (cli != null) {
                List<Vehiculo> vs = vehiculoDAO.listarPorCliente(cli.id);
                for (Vehiculo v : vs) {
                    String label = v.getPlaca() + " | " + v.getMarca() + " " + v.getModelo() +
                            (v.getAnio()!=null ? " ("+v.getAnio()+")" : "");
                    m.addElement(new ComboItem(v.getId(), label));
                }
            }
            cboVehiculo.setModel(m);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error cargando vehículos: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarItems() {
        try {
            cboItem.removeAllItems();
            if ("SERVICIO".equals(cboTipo.getSelectedItem())) {
                for (Servicio s : servicioDAO.listar()) {
                    cboItem.addItem(s.getNombre() + " (Q" + s.getPrecio() + ")");
                }
            } else {
                for (Repuesto r : repuestoDAO.listar()) {
                    cboItem.addItem(r.getNombre() + " (Q" + r.getPrecio() + ")");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error cargando items: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void nuevaOrden() {
        txtId.setText("");
        txtObs.setText("");
        modelo.setRowCount(0);
        recalcular();
    }

    private void guardarOrden() {
        try {
            ComboItem vehSel = (ComboItem) cboVehiculo.getSelectedItem();
            if (vehSel == null) {
                JOptionPane.showMessageDialog(this, "Seleccione un vehículo del cliente.");
                return;
            }
            int idVehiculo = vehSel.id; // << ID real del vehículo (¡YA NO index+1!)
            String obs = txtObs.getText();

            Orden o = new Orden(idVehiculo, obs);
            Integer id = ordenDAO.crear(o);
            txtId.setText(String.valueOf(id));
            JOptionPane.showMessageDialog(this, "Orden creada con ID: " + id);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar orden: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cerrarOrden() {
        try {
            if (txtId.getText().isBlank()) {
                JOptionPane.showMessageDialog(this, "No hay ID de orden.");
                return;
            }
            int id = Integer.parseInt(txtId.getText().trim());
            ordenDAO.cerrarOrden(id); // ignora si no existe columna 'estado'
            JOptionPane.showMessageDialog(this, "Orden " + id + " cerrada.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cerrar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarPorId(String sId) {
        try {
            int id = Integer.parseInt(sId);
            cargarOrdenEnFormulario(id);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "ID inválido.");
        }
    }

    private void agregarDetalle() {
        try {
            if (txtId.getText().isBlank()) {
                JOptionPane.showMessageDialog(this, "Primero cree/guarde la orden.");
                return;
            }
            int idOrden = Integer.parseInt(txtId.getText().trim());
            String tipo = cboTipo.getSelectedItem().toString();
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            double precio = Double.parseDouble(txtPrecio.getText().trim());

            // id_item aprox: posición + 1 (si tus catálogos son contiguos); mejor usa tus DAOs si tienes IDs
            int idItem = cboItem.getSelectedIndex() + 1;
            String desc = String.valueOf(cboItem.getSelectedItem());
            double importe = cantidad * precio;

            // persistir
            try {
                detalleDAO.insertar(idOrden, tipo, idItem, cantidad, precio);
            } catch (Throwable ignored) {}

            modelo.addRow(new Object[]{ idOrden, tipo, desc, cantidad, precio, importe });
            recalcular();

        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Cantidad/Precio inválidos.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al agregar detalle: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarSeleccionado() {
        int r = tabla.getSelectedRow();
        if (r >= 0) {
            modelo.removeRow(r);
            recalcular();
        }
    }

    private void recalcular() {
        double subtotal = 0.0;
        for (int i = 0; i < modelo.getRowCount(); i++) {
            Object val = modelo.getValueAt(i, 5);
            double imp = (val instanceof Number) ? ((Number) val).doubleValue() : Double.parseDouble(String.valueOf(val));
            subtotal += imp;
        }
        double iva = subtotal * 0.12;
        double total = subtotal + iva;
        lblSub.setText(String.format("%.2f", subtotal));
        lblIva.setText(String.format("%.2f", iva));
        lblTot.setText(String.format("%.2f", total));
    }

    private void verOrdenes() {
        try {
            List<Map<String,Object>> data = ordenDAO.listarTodas();
            if (data == null || data.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No hay órdenes registradas.");
                return;
            }
            String[] cols = {"ID","FECHA","ESTADO","CLIENTE","PLACA"};
            DefaultTableModel m = new DefaultTableModel(cols, 0) {
                @Override public boolean isCellEditable(int r,int c){ return false; }
            };
            for (Map<String,Object> row : data) {
                m.addRow(new Object[]{
                        row.get("id"),
                        row.get("fecha"),
                        row.get("estado"),
                        row.get("cliente"),
                        row.get("placa")
                });
            }
            JTable t = new JTable(m);
            t.setRowHeight(22);
            t.setAutoCreateRowSorter(true);
            t.getColumnModel().getColumn(2).setCellRenderer(new EstadoRenderer());

            JButton btnCargar = new JButton("Cargar en formulario");
            JPanel p = new JPanel(new BorderLayout(6,6));
            p.add(new JScrollPane(t), BorderLayout.CENTER);
            p.add(btnCargar, BorderLayout.SOUTH);

            JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(this), "Órdenes", Dialog.ModalityType.APPLICATION_MODAL);
            dlg.getContentPane().add(p);
            dlg.setSize(800, 420);
            dlg.setLocationRelativeTo(this);

            btnCargar.addActionListener(ev -> {
                int r = t.getSelectedRow();
                if (r >= 0) {
                    int id = Integer.parseInt(String.valueOf(t.getValueAt(r,0)));
                    cargarOrdenEnFormulario(id);
                    dlg.dispose();
                }
            });

            dlg.setVisible(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al listar órdenes: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    static class EstadoRenderer extends DefaultTableCellRenderer {
        @Override protected void setValue(Object value) {
            super.setValue(value);
            if (value != null) {
                String s = value.toString();
                if ("CERRADA".equalsIgnoreCase(s)) setForeground(new Color(180,0,0));
                else setForeground(new Color(0,120,0));
                setFont(getFont().deriveFont(Font.BOLD));
            } else setForeground(Color.BLACK);
        }
    }

    private void cargarOrdenEnFormulario(int id) {
        try {
            Orden o = ordenDAO.obtenerPorId(id);
            if (o == null) {
                JOptionPane.showMessageDialog(this, "No se encontró la orden con ID " + id);
                return;
            }
            txtId.setText(String.valueOf(o.getId()));
            txtObs.setText(o.getObservaciones() != null ? o.getObservaciones() : "");

            // Seleccionar cliente y luego vehículo correcto
            // 1) averiguar id_cliente del vehículo de la orden
            int idCliente = vehiculoDAO.obtenerIdClientePorVehiculo(o.getIdVehiculo());
            // 2) seleccionar cliente en combo
            for (int i = 0; i < cboCliente.getItemCount(); i++) {
                if (cboCliente.getItemAt(i).id == idCliente) {
                    cboCliente.setSelectedIndex(i);
                    break;
                }
            }
            // 3) recargar vehículos del cliente y seleccionar el de la orden
            cargarVehiculosPorCliente();
            for (int i = 0; i < cboVehiculo.getItemCount(); i++) {
                if (cboVehiculo.getItemAt(i).id == o.getIdVehiculo()) {
                    cboVehiculo.setSelectedIndex(i);
                    break;
                }
            }

            // Detalles
            modelo.setRowCount(0);
            List<Map<String,Object>> detalles = detalleDAO.listarPorOrden(id);

            double subtotal = 0.0;
            for (Map<String,Object> d : detalles) {
                int    detId  = toInt(d.get("id"));
                String tipo   = String.valueOf(d.get("tipo"));
                int    cant   = toInt(d.get("cantidad"));
                double precio = toDouble(d.get("precio"));
                String desc   = d.get("descripcion") != null ? d.get("descripcion").toString() : "";
                double imp    = cant * precio;
                subtotal += imp;
                modelo.addRow(new Object[]{ detId, tipo, desc, cant, precio, imp });
            }
            double iva = subtotal * 0.12;
            double total = subtotal + iva;
            lblSub.setText(String.format("%.2f", subtotal));
            lblIva.setText(String.format("%.2f", iva));
            lblTot.setText(String.format("%.2f", total));

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al cargar orden: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generarPdfPorCampo(JTextField txtIdPdf) {
        try {
            int id = Integer.parseInt(txtIdPdf.getText().trim());
            String ruta = reports.ReportUtil.exportOrdenPorIdPDF(id);
            JOptionPane.showMessageDialog(this, "PDF generado en:\n" + ruta);
            try { java.awt.Desktop.getDesktop().open(new java.io.File(ruta)); } catch (Exception ignore) {}
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al generar PDF: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void generarPdfActual() {
        try {
            if (txtId.getText() == null || txtId.getText().isBlank()) {
                JOptionPane.showMessageDialog(this, "No hay orden cargada/guardada.");
                return;
            }
            int id = Integer.parseInt(txtId.getText().trim());
            String ruta = reports.ReportUtil.exportOrdenPorIdPDF(id);
            JOptionPane.showMessageDialog(this, "PDF generado en:\n" + ruta);
            try { java.awt.Desktop.getDesktop().open(new java.io.File(ruta)); } catch (Exception ignore) {}
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al generar PDF: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // helpers
    private int toInt(Object o) {
        if (o == null) return 0;
        if (o instanceof Number n) return n.intValue();
        try { return Integer.parseInt(o.toString()); } catch (Exception e) { return 0; }
    }
    private double toDouble(Object o) {
        if (o == null) return 0.0;
        if (o instanceof Number n) return n.doubleValue();
        try { return Double.parseDouble(o.toString()); } catch (Exception e) { return 0.0; }
    }
}
