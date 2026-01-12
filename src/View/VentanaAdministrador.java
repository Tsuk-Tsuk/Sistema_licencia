package View;

import Controller.VentanaManager;
import Model.UsuarioDAO;
import Utils.HashUtil;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class VentanaAdministrador extends JFrame {
    private JPanel PerfilAdmin;
    private JButton registrarSolicitantesButton;
    private JButton tramitesButton;
    private JButton generarButton;
    private JButton usuariosButton;
    private JButton reportesButton; // ahora será Registrar Usuario
    private JButton cerrarSesionButton;
    private JLabel tipoUsuario;
    private JLabel nombreUsuario;
    private JButton licenciasButton;

    public VentanaAdministrador(String cedula) {
        setContentPane(PerfilAdmin);
        setVisible(true);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setTitle("Sistema de Licencias");
        pack();
        setLocationRelativeTo(null);

        nombreUsuario.setText(cedula);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                VentanaManager.cambiar(VentanaAdministrador.this, new Login());
            }
        });

        cerrarSesionButton.addActionListener(e -> {
            dispose();
            JOptionPane.showMessageDialog(null, "Cierre de sesión exitoso");
            new Login().setVisible(true);
        });

        registrarSolicitantesButton.addActionListener(e -> {
            dispose();
            new Registro(cedula, "ADMIN").setVisible(true);
        });

        tramitesButton.addActionListener(e -> {
            dispose();
            new GestionDeTramites(cedula, "ADMIN").setVisible(true);
        });

        generarButton.addActionListener(e -> {
            dispose();
            new TipoDeLicencias(cedula, "ADMIN").setVisible(true);
        });

        // 🔹 BOTÓN CAMBIADO: REGISTRO DE USUARIO PLATAFORMA
        reportesButton.addActionListener(e -> registrarUsuarioPlataforma());

        usuariosButton.addActionListener(e -> {
            String cedulaSolicitante = JOptionPane.showInputDialog(
                    "Digite la cédula del Usuario a modificar:"
            );

            if (cedulaSolicitante == null || cedulaSolicitante.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Operación cancelada");
                return;
            }

            boolean plataforma = UsuarioDAO.verificarCedulaPlataforma(cedulaSolicitante);
            boolean solicitante = UsuarioDAO.verificarCedula(cedulaSolicitante);

            if (!plataforma && !solicitante) {
                JOptionPane.showMessageDialog(
                        null,
                        "Usuario no encontrado",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            dispose();
            new GestionDeUsuarios(
                    cedula,
                    "ADMIN",
                    cedulaSolicitante,
                    plataforma ? "usuariosPlataforma" : "usuariosSolicitantes"
            ).setVisible(true);
        });

        licenciasButton.addActionListener(e -> {
            dispose();
            new DetallesDeLicencias(cedula, "ADMIN").setVisible(true);
        });
    }

    // ===============================
    // MÉTODO NUEVO
    // ===============================
    private void registrarUsuarioPlataforma() {

        JTextField txtCedula = new JTextField();
        JPasswordField txtClave = new JPasswordField();
        JComboBox<String> comboRol = new JComboBox<>(new String[]{"ADMIN", "ANALISTA"});

        Object[] mensaje = {
                "Cédula:", txtCedula,
                "Contraseña:", txtClave,
                "Rol:", comboRol
        };

        int opcion = JOptionPane.showConfirmDialog(
                this,
                mensaje,
                "Registrar Usuario Plataforma",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (opcion != JOptionPane.OK_OPTION) return;

        String cedula = txtCedula.getText().trim();
        String clave = new String(txtClave.getPassword());
        String rol = comboRol.getSelectedItem().toString();

        if (cedula.isEmpty() || clave.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Todos los campos son obligatorios");
            return;
        }

        if (cedula.length() != 10) {
            JOptionPane.showMessageDialog(null, "La cédula debe tener 10 dígitos");
            return;
        }

        String claveHash = HashUtil.hash(clave);

        boolean registrado = UsuarioDAO.registrarUsuarioPlataforma(
                cedula,
                claveHash,
                rol,
                "ACTIVO"
        );

        if (registrado) {
            JOptionPane.showMessageDialog(null, "Usuario registrado correctamente");
        } else {
            JOptionPane.showMessageDialog(
                    null,
                    "El usuario ya existe",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
