/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : INTERFAZ PARA CONTROLAR EL PANEL GRAFICO DE REPUESTOS


*/
package ui;

import Repuesto.Repuesto;
import Repuesto.RepuestoDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RepuestosPanel extends JPanel {

    private final RepuestoDAO dao = new RepuestoDAO();
    private JTextField txtId=new JTextField(), txtNombre=new JTextField(), txtPrecio=new JTextField();
    private DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","NOMBRE","PRECIO"},0){ @Override public boolean isCellEditable(int r,int c){ return false; }};
    private JTable tabla=new JTable(model);

    public RepuestosPanel(){
        setLayout(new BorderLayout(8,8));
        JPanel form=new JPanel(new GridLayout(3,2,6,6));
        form.setBorder(BorderFactory.createTitledBorder("Repuesto"));
        txtId.setEnabled(false);
        form.add(new JLabel("ID:")); form.add(txtId);
        form.add(new JLabel("Nombre:")); form.add(txtNombre);
        form.add(new JLabel("Precio:")); form.add(txtPrecio);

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
            }
        });

        cargar();
    }

    private void cargar(){ try{
        model.setRowCount(0);
        for(Repuesto r: dao.listar()) model.addRow(new Object[]{ r.getId(), r.getNombre(), r.getPrecio() });
    }catch(Exception ex){ error(ex); } }

    private void guardar(){ try{
        dao.guardar(new Repuesto(null, txtNombre.getText(), Double.valueOf(txtPrecio.getText()))); cargar(); limpiar();
    }catch(Exception ex){ error(ex); } }

    private void actualizar(){ try{
        if(txtId.getText().isEmpty()){ msg("Selecciona un registro."); return; }
        dao.actualizar(new Repuesto(Integer.valueOf(txtId.getText()), txtNombre.getText(), Double.valueOf(txtPrecio.getText()))); cargar();
    }catch(Exception ex){ error(ex); } }

    private void eliminar(){ try{
        if(txtId.getText().isEmpty()){ msg("Selecciona un registro."); return; }
        if(JOptionPane.showConfirmDialog(this,"¿Eliminar?","Confirmar",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){
            dao.eliminar(Integer.parseInt(txtId.getText())); cargar(); limpiar();
        }
    }catch(Exception ex){ error(ex); } }

    private void limpiar(){ txtId.setText(""); txtNombre.setText(""); txtPrecio.setText(""); }
    private void msg(String s){ JOptionPane.showMessageDialog(this,s); }
    private void error(Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(this,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE); }
}
