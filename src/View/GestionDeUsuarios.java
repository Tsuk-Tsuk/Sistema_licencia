package View;

import Controller.VentanaManager;
import Model.UsuarioDAO;
import Utils.HashUtil;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.atomic.AtomicReference;

public class GestionDeUsuarios extends JFrame {

    // ===== COMPONENTES BINDEADOS DEL .form =====
    private JPanel GestionUsuarios;

    private JTextField txtCedulaCambios;
    private JPasswordField txtPasswordCambios;

    private JLabel txtCedulaActual;
    private JLabel txtRolActual;
    private JLabel txtEstadoActual;

    // 🔴 ESTE CAMPO EXISTE EN EL .form, DEBE EXISTIR AQUÍ
    private JLabel txtPasswordActual;

    private JComboBox<String> CombBoxRol;

    private JButton guardarButton;
    private JButton activarButton;
    private JButton bloquearButton;

    // ===== CONSTRUCTOR =====
    public GestionDeUsuarios(String cedula,
                             String rol,
                             String cedulaSolicitante,
                             String table) {

        setContentPane(GestionUsuarios);
        setTitle("Sistema de Licencias");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        // ===== MANEJO DE CIERRE =====
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if ("ADMIN".equals(rol)) {
                    VentanaManager.cambiar(
                            GestionDeUsuarios.this,
                            new VentanaAdministrador(cedula)
                    );
                } else if ("ANALISTA".equals(rol)) {
                    VentanaManager.cambiar(
                            GestionDeUsuarios.this,
                            new VentanaAnalista(cedula)
                    );
                }
            }
        });

        // ===== CARGA DE DATOS =====
        String datos = UsuarioDAO.datosActuales(
                cedulaSolicitante,
                table
        );

        String cedulaActual;
        String rolActual;
        String estadoActual;

        if ("usuariosPlataforma".equals(table)) {
            String[] partes = datos.split("/");
            cedulaActual = partes[0];
            rolActual = partes[1];
            estadoActual = partes[2];
        } else {
            String[] partes = datos.split("/");
            cedulaActual = partes[0];
            estadoActual = partes[1];
            rolActual = "Ninguno";
            CombBoxRol.setEnabled(false);
        }

        txtCedulaActual.setText(cedulaActual);
        txtRolActual.setText(rolActual);
        txtEstadoActual.setText(estadoActual);

        // No se muestra contraseña real (seguridad)
        txtPasswordActual.setText("********");

        AtomicReference<String> estadoNuevo =
                new AtomicReference<>(estadoActual);

        // ===== BOTONES DE ESTADO =====
        activarButton.addActionListener(e -> {
            estadoNuevo.set("ACTIVO");
            txtEstadoActual.setText("ACTIVO");
        });

        bloquearButton.addActionListener(e -> {
            estadoNuevo.set("BLOQUEADO");
            txtEstadoActual.setText("BLOQUEADO");
        });

        // ===== GUARDAR CAMBIOS =====
        guardarButton.addActionListener(e -> {

            String nuevaCedula = txtCedulaCambios.getText().trim();
            if (nuevaCedula.isEmpty()) {
                nuevaCedula = cedulaActual;
            } else if (nuevaCedula.length() != 10) {
                JOptionPane.showMessageDialog(
                        this,
                        "La cédula debe tener 10 dígitos",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            Object seleccionado = CombBoxRol.getSelectedItem();
            String nuevoRol =
                    (seleccionado != null)
                            ? seleccionado.toString()
                            : rolActual;

            String password = new String(
                    txtPasswordCambios.getPassword()
            );

            if (password.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Ingrese una nueva contraseña",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            password = HashUtil.hash(password);

            UsuarioDAO.actalizarDatos(
                    cedulaActual,
                    nuevaCedula,
                    nuevoRol,
                    password,
                    estadoNuevo.get(),
                    table
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Usuario modificado correctamente"
            );

            dispose();
            new VentanaAdministrador(cedula);
        });
    }
}
