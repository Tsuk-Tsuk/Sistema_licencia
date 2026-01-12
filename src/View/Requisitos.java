package View;

import Controller.VentanaManager;
import Model.UsuarioDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class Requisitos extends JFrame {

    private JCheckBox ChBoxCertificado_f;
    private JCheckBox ChBoxPago_t;
    private JCheckBox ChBoxPago_f;
    private JCheckBox ChBoxMultas_t;
    private JCheckBox ChBoxMultas_f;
    private JCheckBox ChBoxCertificado_t;
    private JButton aceptarCambiosButton;
    private JButton rechazarButton;
    private JPanel Requisitos;
    private JLabel requisitoIcon;

    public Requisitos(String cedula, String cedulaSolicitante, String resultados, String usuario) {

        setContentPane(Requisitos);
        setTitle("Sistema de Licencias");
        setSize(420, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setVisible(true);

        // 🔒 Blindaje del icono (para que NO falle nunca)
        if (requisitoIcon != null) {
            ImageIcon icon = new ImageIcon(getClass().getResource("/img/tramite.png"));
            Image img = icon.getImage().getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            requisitoIcon.setIcon(new ImageIcon(img));
        }

        // 🎨 Estilo visual (NO afecta lógica)
        estilizarComponentes();

        // 🔁 Cerrar ventana
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                volver(cedula, usuario);
            }
        });

        // ================= DATOS =================
        String[] partes = resultados.split("/");

        String certMedO = "0";
        String pagoO = "0";
        String multaO = "0";
        String obsO = "Ninguna";

        if (partes.length == 4) {
            certMedO = partes[0];
            pagoO = partes[1];
            multaO = partes[2];
            obsO = partes[3];
        }

        ChBoxCertificado_t.setSelected(certMedO.equals("1"));
        ChBoxCertificado_f.setSelected(certMedO.equals("0"));

        ChBoxPago_t.setSelected(pagoO.equals("1"));
        ChBoxPago_f.setSelected(pagoO.equals("0"));

        ChBoxMultas_t.setSelected(multaO.equals("1"));
        ChBoxMultas_f.setSelected(multaO.equals("0"));


        // ================= BOTÓN ACEPTAR =================
        aceptarCambiosButton.addActionListener(e -> {

            String certMedNuevo = ChBoxCertificado_t.isSelected() ? "1" : "0";
            String pagoNuevo = ChBoxPago_t.isSelected() ? "1" : "0";
            String multaNuevo = ChBoxMultas_t.isSelected() ? "1" : "0";
            String ejecucion = UsuarioDAO.actualizarRequisitos(
                    certMedNuevo, pagoNuevo, multaNuevo, "Ninguna", cedulaSolicitante
            );

            if (ejecucion.equals("Exitoso")) {
                UsuarioDAO.actualizarEstado(cedulaSolicitante);
                JOptionPane.showMessageDialog(null, "Actualización exitosa");
                dispose();
                volver(cedula, usuario);
            } else {
                JOptionPane.showMessageDialog(null, "No se pudo actualizar");
            }
        });

        // ================= BOTÓN RECHAZAR =================
        rechazarButton.addActionListener(e -> {
            JOptionPane.showMessageDialog(null, "Cambios cancelados");
            dispose();
            volver(cedula, usuario);
        });
    }

    // ================= MÉTODOS AUXILIARES =================

    private void volver(String cedula, String usuario) {
        if (usuario.equals("ADMIN")) {
            VentanaManager.cambiar(this, new VentanaAdministrador(cedula));
        } else if (usuario.equals("ANALISTA")) {
            VentanaManager.cambiar(this, new VentanaAnalista(cedula));
        }
    }

    private void estilizarComponentes() {
        JCheckBox[] checks = {
                ChBoxCertificado_t, ChBoxCertificado_f,
                ChBoxPago_t, ChBoxPago_f,
                ChBoxMultas_t, ChBoxMultas_f
        };

        for (JCheckBox c : checks) {
            c.setOpaque(false);
            c.setPreferredSize(new Dimension(26, 26));
        }
    }
}
