/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : FACILITA LA RELACION ENTRE CLIENTES Y LOS VEHICULOS DESDE LA INTERFAZ


*/
package ui;

import Cliente.Cliente;
import Cliente.ClienteDAO;
import Vehiculo.Vehiculo;
import Vehiculo.VehiculoDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VehiculosPanel extends JPanel {

    private final VehiculoDAO dao = new VehiculoDAO();
    private final ClienteDAO cdao = new ClienteDAO();

    private JTextField txtId=new JTextField(), txtPlaca=new JTextField(), txtMarca=new JTextField(), txtModelo=new JTextField(), txtAnio=new JTextField();
    private JComboBox<Cliente> cboCliente=new JComboBox<>();

    private DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","CLIENTE","PLACA","MARCA","MODELO","AÑO"},0){
        @Override public boolean isCellEditable(int r,int c){ return false; }
    };
    private JTable tabla=new JTable(model);

    public VehiculosPanel(){
        setLayout(new BorderLayout(8,8));
        JPanel form=new JPanel(new GridLayout(6,2,6,6));
        form.setBorder(BorderFactory.createTitledBorder("Vehículo"));
        txtId.setEnabled(false);
        form.add(new JLabel("ID:")); form.add(txtId);
        form.add(new JLabel("Cliente:")); form.add(cboCliente);
        form.add(new JLabel("Placa:")); form.add(txtPlaca);
        form.add(new JLabel("Marca:")); form.add(txtMarca);
        form.add(new JLabel("Modelo:")); form.add(txtModelo);
        form.add(new JLabel("Año:")); form.add(txtAnio);

        JPanel btns=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bNuevo=new JButton("Nuevo"), bGuardar=new JButton("Guardar"), bAct=new JButton("Actualizar"), bDel=new JButton("Eliminar"), bRef=new JButton("Refrescar");
        btns.add(bNuevo); btns.add(bGuardar); btns.add(bAct); btns.add(bDel); btns.add(bRef);

        add(form,BorderLayout.NORTH);
        add(new JScrollPane(tabla),BorderLayout.CENTER);
        add(btns,BorderLayout.SOUTH);

        bRef.addActionListener(e->{ cargarClientes(); cargar(); });
        bNuevo.addActionListener(e->limpiar());
        bGuardar.addActionListener(e->guardar());
        bAct.addActionListener(e->actualizar());
        bDel.addActionListener(e->eliminar());

        tabla.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting() && tabla.getSelectedRow()>=0){
                int r=tabla.getSelectedRow();
                txtId.setText(String.valueOf(model.getValueAt(r,0)));
                seleccionarCliente((String)model.getValueAt(r,1));
                txtPlaca.setText(String.valueOf(model.getValueAt(r,2)));
                txtMarca.setText(String.valueOf(model.getValueAt(r,3)));
                txtModelo.setText(String.valueOf(model.getValueAt(r,4)));
                txtAnio.setText(String.valueOf(model.getValueAt(r,5)));
            }
        });

        cargarClientes(); cargar();
    }

    private void cargarClientes(){
        try{
            cboCliente.removeAllItems();
            for(Cliente c: cdao.listar()) cboCliente.addItem(c);
        }catch(Exception ex){ error(ex); }
    }
    private void seleccionarCliente(String nombre){
        for(int i=0;i<cboCliente.getItemCount();i++)
            if(cboCliente.getItemAt(i).getNombre().equals(nombre)){ cboCliente.setSelectedIndex(i); break; }
    }

    private void cargar(){
        try{
            model.setRowCount(0);
            for(Vehiculo v: dao.listar()){
                String nombreCliente = "ID "+v.getIdCliente();
                for(int i=0;i<cboCliente.getItemCount();i++)
                    if(cboCliente.getItemAt(i).getId().equals(v.getIdCliente())){ nombreCliente = cboCliente.getItemAt(i).getNombre(); break; }
                model.addRow(new Object[]{ v.getId(), nombreCliente, v.getPlaca(), v.getMarca(), v.getModelo(), v.getAnio() });
            }
        }catch(Exception ex){ error(ex); }
    }

    private void guardar(){ try{
        Cliente c = (Cliente) cboCliente.getSelectedItem();
        Integer anio = txtAnio.getText().isEmpty()? null : Integer.valueOf(txtAnio.getText());
        Vehiculo v = new Vehiculo(null, c.getId(), txtPlaca.getText(), txtMarca.getText(), txtModelo.getText(), anio);
        dao.guardar(v); cargar(); limpiar();
    }catch(Exception ex){ error(ex); } }

    private void actualizar(){ try{
        if(txtId.getText().isEmpty()){ msg("Selecciona un registro."); return; }
        Cliente c = (Cliente) cboCliente.getSelectedItem();
        Integer anio = txtAnio.getText().isEmpty()? null : Integer.valueOf(txtAnio.getText());
        Vehiculo v = new Vehiculo(Integer.valueOf(txtId.getText()), c.getId(), txtPlaca.getText(), txtMarca.getText(), txtModelo.getText(), anio);
        dao.actualizar(v); cargar();
    }catch(Exception ex){ error(ex); } }

    private void eliminar(){ try{
        if(txtId.getText().isEmpty()){ msg("Selecciona un registro."); return; }
        if(JOptionPane.showConfirmDialog(this,"¿Eliminar vehículo?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            dao.eliminar(Integer.parseInt(txtId.getText())); cargar(); limpiar();
        }
    }catch(Exception ex){ error(ex); } }

    private void limpiar(){ txtId.setText(""); txtPlaca.setText(""); txtMarca.setText(""); txtModelo.setText(""); txtAnio.setText(""); }
    private void msg(String s){ JOptionPane.showMessageDialog(this,s); }
    private void error(Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
}
