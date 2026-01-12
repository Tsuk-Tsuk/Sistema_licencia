package View;

import Model.UsuarioDAO;
import Utils.HashUtil;
import java.awt.*;
import javax.swing.*;

public class Login extends JFrame {
    private JTextField txtUsuario;
    private JButton ingresarButton;
    private JPanel LoginPane;
    private JPasswordField txtPassword;

    public Login() {
        setContentPane(LoginPane);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("Login");
        setVisible(true);
        setSize(650, 400);
        setLocationRelativeTo(null);

        ImageIcon userIcon = new ImageIcon(
                getClass().getResource("/img/user.png")
        );
        ImageIcon userPass = new ImageIcon(
                getClass().getResource("/img/pass.png")
        );
        // 🔹 Bordes redondeados para los campos
        txtUsuario.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        // 🔹 Botón con estilo moderno
        ingresarButton.setFocusPainted(false);
        ingresarButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 1, true));
        ingresarButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 🔹 Hover effect (cambia color al pasar el mouse)
        ingresarButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                ingresarButton.setBackground(new Color(0, 120, 215)); // azul más claro
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                ingresarButton.setBackground(new Color(-16737844)); // azul original
            }
        });

        ingresarButton.addActionListener(e -> {
            String usuario = txtUsuario.getText().trim();
            String password = String.valueOf(txtPassword.getPassword());
            String passwordHash = HashUtil.hash(password);

            // 1. Validar bloqueo primero Plataforma
            String estado = UsuarioDAO.estadoUsuario(usuario);
            if ("BLOQUEADO".equals(estado)) {
                JOptionPane.showMessageDialog(
                        null,
                        "Su usuario está bloqueado, contacte con el administrador",
                        "BLOQUEADO",
                        JOptionPane.WARNING_MESSAGE
                );
                txtUsuario.setText("");
                txtPassword.setText("");
                return;
            }

            // Bloqueo Solicitantes
            String estadoS = UsuarioDAO.estadoUsuarioSolicitante(usuario);
            if ("BLOQUEADO".equals(estadoS)) {
                JOptionPane.showMessageDialog(
                        null,
                        "Su usuario está bloqueado, contacte con el administrador",
                        "BLOQUEADO",
                        JOptionPane.WARNING_MESSAGE
                );
                txtUsuario.setText("");
                txtPassword.setText("");
                return;
            }

            // 2. Validar usuario plataforma
            String tipoUsuario = UsuarioDAO.existeUsuario(usuario, passwordHash);
            if ("ADMINISTRADOR".equals(tipoUsuario)) {
                UsuarioDAO.modificarIntentos(usuario);
                new VentanaAdministrador(usuario).setVisible(true);
                dispose();
                return;
            }
            if ("ANALISTA".equals(tipoUsuario)) {
                UsuarioDAO.modificarIntentos(usuario);
                new VentanaAnalista(usuario).setVisible(true);
                dispose();
                return;
            }

            // 3. Validar solicitante
            String tipoUserSol = UsuarioDAO.existeSolicitante(usuario, passwordHash);
            if (!"No encontrado".equals(tipoUserSol)) {
                UsuarioDAO.modificarIntentosSolicitantes(usuario);
                new VentanaUsuario(usuario).setVisible(true);
                dispose();
                return;
            }

            // 4. Fallo de login → manejar intentos
            if (!UsuarioDAO.estadoUsuario(usuario).isEmpty()) {
                // Existe como usuario plataforma
                String intentos = UsuarioDAO.intentos(usuario);
                mostrarMensajeIntentos(intentos);

            } else if (!UsuarioDAO.estadoUsuarioSolicitante(usuario).isEmpty()) {
                // Existe como solicitante
                String intentosS = UsuarioDAO.intentosSolicitantes(usuario);
                mostrarMensajeIntentos(intentosS);

            } else {
                // No existe en ningún lado
                JOptionPane.showMessageDialog(
                        null,
                        "Usuario no encontrado",
                        "ERROR",
                        JOptionPane.ERROR_MESSAGE
                );
            }

            txtUsuario.setText("");
            txtPassword.setText("");
        });
    }

    private void mostrarMensajeIntentos(String intentos) {
        if ("BLOQUEADO".equals(intentos)) {
            JOptionPane.showMessageDialog(
                    null,
                    "Ha superado el número de intentos. Usuario bloqueado.",
                    "BLOQUEADO",
                    JOptionPane.WARNING_MESSAGE
            );
        } else {
            JOptionPane.showMessageDialog(
                    null,
                    "Credenciales incorrectas. Intento " + intentos + " de 3",
                    "ADVERTENCIA",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
