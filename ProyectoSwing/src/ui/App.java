/* Chimaltenango 01 de octubre de 2025
PROGRAMADOR; DEIVIN FRANCISCO ARANA ARGUETA 
DESCRIPCION : ES EL PUNTO DE ENTRADA PARA USAR EL PROGRAMA 


*/
package ui;

import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainMenuFrame f = new MainMenuFrame();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
