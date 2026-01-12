package View;

import Controller.VentanaManager;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class VentanaAnalista extends JFrame {
    private JLabel txtTipoUsuario;
    private JLabel txtNombreUsuario;
    private JButton registrarButton;
    private JButton tramitesButton;
    private JButton generarButton;
    private JButton cerrarSesionButton;
    private JPanel PerfilAnalista;

    public VentanaAnalista(String nombreUsuario) {
        setContentPane(PerfilAnalista);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setVisible(true);
        setTitle("Sistema de Licencias");
        pack();
        setLocationRelativeTo(null);

        ImageIcon analistaIcon = new ImageIcon(
                getClass().getResource("/img/analista.png")
        );

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                VentanaManager.cambiar(VentanaAnalista.this, new Login());
            }
        });

        txtNombreUsuario.setText(nombreUsuario);

        registrarButton.addActionListener(e -> {
            dispose();
            new Registro(nombreUsuario,"ANALISTA").setVisible(true);
        });


        tramitesButton.addActionListener(e -> {
            dispose();
            new GestionDeTramites(nombreUsuario,"ANALISTA").setVisible(true);
        });

        generarButton.addActionListener(e->{
            dispose();
            new TipoDeLicencias(nombreUsuario,"ANALISTA").setVisible(true);
        });
    }
}
