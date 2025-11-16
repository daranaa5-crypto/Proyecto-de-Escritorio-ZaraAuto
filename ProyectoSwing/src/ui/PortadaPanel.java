/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : PANEL GRAFICO PARA LA PANTALLA PRINCIPAL


*/
package ui;

import javax.swing.*;
import java.awt.*;

public class PortadaPanel extends JPanel {

    public PortadaPanel() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

       
        int ancho = 700;  
        int alto  = 500;  

        JLabel lblTitulo = new JLabel("ZARAAUTO - Sistema de Taller Mecánico", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setForeground(new Color(40, 40, 40));
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));

        JLabel lblLogo = new JLabel("", SwingConstants.CENTER);
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/resources/Logozaraauto.png"));
            Image img = icon.getImage().getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
            lblLogo.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            lblLogo.setText("⚠️ No se encontró la imagen del logo (Logozaraauto.jpg)");
            lblLogo.setForeground(Color.RED);
        }

        JLabel lblPie = new JLabel("Diereccion : 2av 1-54 Zaragoza, Chimaltenango      Tel: 7847-1243", SwingConstants.CENTER);
        lblPie.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblPie.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));
        lblPie.setForeground(new Color(80, 80, 80));

        add(lblTitulo, BorderLayout.NORTH);
        add(lblLogo, BorderLayout.CENTER);
        add(lblPie, BorderLayout.SOUTH);
    }
}
