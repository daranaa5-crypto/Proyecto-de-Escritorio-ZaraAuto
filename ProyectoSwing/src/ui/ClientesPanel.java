/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : ES LA VISTA INTERACTIVA DEL USUARIO PARA USAR EL CRUD DE CLIENTE


*/
package ui;

import Cliente.Cliente;
import Cliente.ClienteDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ClientesPanel extends JPanel {

    private final ClienteDAO dao = new ClienteDAO();

    private JTextField txtId=new JTextField();
    private JTextField txtNombre=new JTextField();
    private JTextField txtTelefono=new JTextField();
    private JTextField txtEmail=new JTextField();
    private JTextField txtDireccion=new JTextField();
    private JTextField txtNit=new JTextField();
    private JTextField txtBuscar=new JTextField();

    private DefaultTableModel model=new DefaultTableModel(
            new Object[]{"ID","NOMBRE","TELÉFONO","EMAIL","DIRECCIÓN","NIT"},0){
        @Override public boolean isCellEditable(int r,int c){ return false; }
    };
    private JTable tabla=new JTable(model);

    public ClientesPanel(){
        setLayout(new BorderLayout(8,8));

        JPanel form=new JPanel(new GridLayout(6,2,6,6));
        form.setBorder(BorderFactory.createTitledBorder("Cliente"));
        txtId.setEnabled(false);
        form.add(new JLabel("ID:")); form.add(txtId);
        form.add(new JLabel("Nombre:")); form.add(txtNombre);
        form.add(new JLabel("Teléfono:")); form.add(txtTelefono);
        form.add(new JLabel("Email:")); form.add(txtEmail);
        form.add(new JLabel("Dirección:")); form.add(txtDireccion);
        form.add(new JLabel("NIT:")); form.add(txtNit);

        JPanel botones=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bNuevo=new JButton("Nuevo");
        JButton bGuardar=new JButton("Guardar");
        JButton bActualizar=new JButton("Actualizar");
        JButton bEliminar=new JButton("Eliminar");
        JButton bRefrescar=new JButton("Refrescar");
        botones.add(bNuevo); botones.add(bGuardar); botones.add(bActualizar); botones.add(bEliminar); botones.add(bRefrescar);

        JPanel search=new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton bBuscar=new JButton("Buscar nombre/NIT");
        txtBuscar.setColumns(18);
        search.add(txtBuscar); search.add(bBuscar);

        JPanel top=new JPanel(new BorderLayout());
        top.add(form,BorderLayout.CENTER);
        top.add(botones,BorderLayout.SOUTH);
        add(top,BorderLayout.NORTH);
        add(new JScrollPane(tabla),BorderLayout.CENTER);
        add(search,BorderLayout.SOUTH);

        // acciones
        bRefrescar.addActionListener(e->cargar());
        bNuevo.addActionListener(e->limpiar());
        bGuardar.addActionListener(e->guardar());
        bActualizar.addActionListener(e->actualizar());
        bEliminar.addActionListener(e->eliminar());
        bBuscar.addActionListener(e->buscar());

        tabla.getSelectionModel().addListSelectionListener(e -> {
            if(!e.getValueIsAdjusting() && tabla.getSelectedRow()>=0){
                int r=tabla.getSelectedRow();
                txtId.setText(String.valueOf(model.getValueAt(r,0)));
                txtNombre.setText(String.valueOf(model.getValueAt(r,1)));
                txtTelefono.setText(String.valueOf(model.getValueAt(r,2)));
                txtEmail.setText(String.valueOf(model.getValueAt(r,3)));
                txtDireccion.setText(String.valueOf(model.getValueAt(r,4)));
                txtNit.setText(String.valueOf(model.getValueAt(r,5)));
            }
        });

        cargar();
    }

    private void cargar(){
        try{
            model.setRowCount(0);
            List<Cliente> data = dao.listar();
            for(Cliente c : data)
                model.addRow(new Object[]{c.getId(),c.getNombre(),c.getTelefono(),c.getEmail(),c.getDireccion(),c.getNit()});
        }catch(Exception ex){ error(ex); }
    }

    private void buscar(){
        try{
            model.setRowCount(0);
            for(Cliente c : dao.buscarPorNombreONit(txtBuscar.getText()))
                model.addRow(new Object[]{c.getId(),c.getNombre(),c.getTelefono(),c.getEmail(),c.getDireccion(),c.getNit()});
        }catch(Exception ex){ error(ex); }
    }

    private void guardar(){
        try{
            Cliente c = new Cliente(null, txtNombre.getText(), txtTelefono.getText(), txtEmail.getText(), txtDireccion.getText(), txtNit.getText());
            Integer id = dao.guardar(c);
            msg("Cliente guardado. ID: "+id);
            cargar(); limpiar();
        }catch(Exception ex){ error(ex); }
    }
    private void actualizar(){
        try{
            if(txtId.getText().isEmpty()){ msg("Selecciona un registro."); return; }
            Cliente c = new Cliente(Integer.valueOf(txtId.getText()), txtNombre.getText(), txtTelefono.getText(), txtEmail.getText(), txtDireccion.getText(), txtNit.getText());
            dao.actualizar(c);
            cargar();
        }catch(Exception ex){ error(ex); }
    }
    private void eliminar(){
        try{
            if(txtId.getText().isEmpty()){ msg("Selecciona un registro."); return; }
            if(JOptionPane.showConfirmDialog(this,"¿Eliminar cliente?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
                dao.eliminar(Integer.parseInt(txtId.getText()));
                cargar(); limpiar();
            }
        }catch(Exception ex){ error(ex); }
    }

    private void limpiar(){ txtId.setText(""); txtNombre.setText(""); txtTelefono.setText(""); txtEmail.setText(""); txtDireccion.setText(""); txtNit.setText(""); }
    private void msg(String s){ JOptionPane.showMessageDialog(this,s); }
    private void error(Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
}
