/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : CONTROLA LA INTERFAZ DE SERVICIOS 


*/
package ui;

import Servicio.Servicio;
import Servicio.ServicioDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ServiciosPanel extends JPanel {

    private final ServicioDAO dao = new ServicioDAO();
    private JTextField txtId=new JTextField(), txtNombre=new JTextField(), txtPrecio=new JTextField();
    private JCheckBox chkManoObra = new JCheckBox("Es mano de obra (por horas)");
    private DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","NOMBRE","PRECIO","MANO OBRA"},0){ @Override public boolean isCellEditable(int r,int c){ return false; }};
    private JTable tabla=new JTable(model);

    public ServiciosPanel(){
        setLayout(new BorderLayout(8,8));
        JPanel form=new JPanel(new GridLayout(4,2,6,6));
        form.setBorder(BorderFactory.createTitledBorder("Servicio"));
        txtId.setEnabled(false);
        form.add(new JLabel("ID:")); form.add(txtId);
        form.add(new JLabel("Nombre:")); form.add(txtNombre);
        form.add(new JLabel("Precio:")); form.add(txtPrecio);
        form.add(new JLabel(" ")); form.add(chkManoObra);

        JPanel btns=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton bNuevo=new JButton("Nuevo"), bGuardar=new JButton("Guardar"), bAct=new JButton("Actualizar"), bDel=new JButton("Eliminar"), bRef=new JButton("Refrescar");
        btns.add(bNuevo); btns.add(bGuardar); btns.add(bAct); btns.add(bDel); btns.add(bRef);

        add(form,BorderLayout.NORTH); add(new JScrollPane(tabla),BorderLayout.CENTER); add(btns,BorderLayout.SOUTH);

        bRef.addActionListener(e->cargar());
        bNuevo.addActionListener(e->limpiar());
        bGuardar.addActionListener(e->guardar());
        bAct.addActionListener(e->actualizar());
        bDel.addActionListener(e->eliminar());

        tabla.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting() && tabla.getSelectedRow()>=0){
                int r=tabla.getSelectedRow();
                txtId.setText(String.valueOf(model.getValueAt(r,0)));
                txtNombre.setText(String.valueOf(model.getValueAt(r,1)));
                txtPrecio.setText(String.valueOf(model.getValueAt(r,2)));
                chkManoObra.setSelected("Sí".equals(String.valueOf(model.getValueAt(r,3))));
            }
        });

        cargar();
    }

    private void cargar(){ try{
        model.setRowCount(0);
        for(Servicio s: dao.listar())
            model.addRow(new Object[]{ s.getId(), s.getNombre(), s.getPrecio(), Boolean.TRUE.equals(s.getEsManoObra()) ? "Sí" : "No" });
    }catch(Exception ex){ error(ex); } }

    private void guardar(){ try{
        Servicio s=new Servicio(null, txtNombre.getText(), Double.valueOf(txtPrecio.getText()), chkManoObra.isSelected());
        dao.guardar(s); cargar(); limpiar();
    }catch(Exception ex){ error(ex); } }

    private void actualizar(){ try{
        if(txtId.getText().isEmpty()){ msg("Selecciona un registro."); return; }
        Servicio s=new Servicio(Integer.valueOf(txtId.getText()), txtNombre.getText(), Double.valueOf(txtPrecio.getText()), chkManoObra.isSelected());
        dao.actualizar(s); cargar();
    }catch(Exception ex){ error(ex); } }

    private void eliminar(){ try{
        if(txtId.getText().isEmpty()){ msg("Selecciona un registro."); return; }
        if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            dao.eliminar(Integer.parseInt(txtId.getText())); cargar(); limpiar();
        }
    }catch(Exception ex){ error(ex); } }

    private void limpiar(){ txtId.setText(""); txtNombre.setText(""); txtPrecio.setText(""); chkManoObra.setSelected(false); }
    private void msg(String s){ JOptionPane.showMessageDialog(this,s); }
    private void error(Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
}
