/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : GESTIONA EL PANEL GRAFICO DE LA PANTALLA PRINCIPAL DE LO QUE NECESITAMOS VER


*/

package ui;

import javax.swing.*;
import java.awt.*;

public class MainMenuFrame extends JFrame {

    public MainMenuFrame() {
        super("ZARAAUTO - Proyecto Final");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Pantalla principal",   new PortadaPanel());
        tabs.addTab("Clientes",  new ClientesPanel());
        tabs.addTab("Vehículos", new VehiculosPanel());
        tabs.addTab("Servicios", new ServiciosPanel());
        tabs.addTab("Repuestos", new RepuestosPanel());
        tabs.addTab("Órdenes",   new OrdenesPanel());

        add(tabs, BorderLayout.CENTER);
    }
}
