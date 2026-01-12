package View;

import Controller.VentanaManager;
import Model.UsuarioDAO;
import Utils.HashUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class RegistroDeUsuarios extends JFrame {
    private JPanel RegistroUsuarios;
    private JButton CREARButton;
    private JTextField txtCedula;
    private JTextField txtClave;
    private JComboBox CombBoxRol;
    private JComboBox CombBoxEstado;
    private JLabel iconNuevo;

    public RegistroDeUsuarios(String cedula, String usuario) {
        setContentPane(RegistroUsuarios);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setVisible(true);
        setTitle("Sistema de Licencias");
        setSize(350, 225);
        setLocationRelativeTo(null);

        ImageIcon Icon = new ImageIcon(
                getClass().getResource("/img/nuevo.png")
        );
        Image img = Icon.getImage().getScaledInstance(45, 45, Image.SCALE_SMOOTH);
        iconNuevo.setIcon(new ImageIcon(img));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (usuario.equals("ADMIN")) {
                    VentanaManager.cambiar(RegistroDeUsuarios.this, new VentanaAdministrador(cedula));
                } else if (usuario.equals("ANALISTA")) {
                    VentanaManager.cambiar(RegistroDeUsuarios.this, new VentanaAnalista(cedula));
                }
            }
        });

        CREARButton.addActionListener(e -> {
            String cedulaI = txtCedula.getText();
            String clave = txtClave.getText();
            String rol = CombBoxRol.getSelectedItem().toString();
            String estado = CombBoxEstado.getSelectedItem().toString();

            // Hash de la clave antes de guardar
            String claveHash = HashUtil.hash(clave);

            if (UsuarioDAO.registrarUsuarioPlataforma(cedulaI, claveHash, rol, estado)) {
                JOptionPane.showMessageDialog(null, "Usuario registrado correctamente");
                dispose();
                new VentanaAdministrador(cedula);
            } else {
                JOptionPane.showMessageDialog(null, "El usuario ya existe");
            }
        });
    }
}

