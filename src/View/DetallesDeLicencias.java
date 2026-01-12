package View;

import Controller.VentanaManager;
import Model.UsuarioDAO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class DetallesDeLicencias extends JFrame {
    private JPanel PanelPrincipal;
    private JTable tablaLicencias;
    public DetallesDeLicencias(String cedulaI, String usuario) {
        setContentPane(PanelPrincipal);
        setTitle("LICENCIAS");
        setVisible(true);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (usuario.equals("ADMIN")){
                    VentanaManager.cambiar(DetallesDeLicencias.this, new VentanaAdministrador(cedulaI));
                }else if (usuario.equals("ANALISTA")){
                    VentanaManager.cambiar(DetallesDeLicencias.this, new VentanaAnalista(cedulaI));
                }
            }
        });

        tablaLicencias.setModel(UsuarioDAO.cargarLicencia());
    }
}
