package View;

import Controller.VentanaManager;
import Model.UsuarioDAO;
import Utils.Conexion_DB;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class GestionDeTramites extends JFrame {

    private JPanel GestionTramitesP;
    private JTable table1;
    private JButton filtrarButton;
    private JButton registrarRequisitosButton;
    private JButton verDetalleButton;
    private JButton registrarExamenButton;
    private JButton generarLicenciaButton;
    private JComboBox<String> ComBoxEstado;

    public GestionDeTramites(String cedula, String usuario) {

        /* ===== CONFIGURACIÓN DE VENTANA ===== */
        setContentPane(GestionTramitesP);
        setTitle("Sistema de Licencias");
        setSize(650, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setVisible(true);


        /* ===== CARGAR COMBO ESTADOS ===== */
        cargarEstadosCombo();

        /* ===== CARGAR TABLA ===== */
        table1.setModel(UsuarioDAO.cargarVistaTramites());
        table1.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        VentanaManager.ajustarColumnas(table1);

        /* ===== EVENTOS ===== */
        configurarEventos(cedula, usuario);
    }

    /* ======================================================
       MÉTODOS
       ====================================================== */

    private void cargarEstadosCombo() {
        ComBoxEstado.removeAllItems();
        ComBoxEstado.addItem("Pendiente");
        ComBoxEstado.addItem("APROBADO");
        ComBoxEstado.addItem("REPROBADO");
        ComBoxEstado.addItem("LicenciaEmitida");
    }

    private void configurarEventos(String cedula, String usuario) {

        /* ===== AL CERRAR VENTANA ===== */
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (usuario.equals("ADMIN")) {
                    VentanaManager.cambiar(
                            GestionDeTramites.this,
                            new VentanaAdministrador(cedula)
                    );
                } else if (usuario.equals("ANALISTA")) {
                    VentanaManager.cambiar(
                            GestionDeTramites.this,
                            new VentanaAnalista(cedula)
                    );
                }
            }
        });

        /* ===== FILTRAR ===== */
        filtrarButton.addActionListener(e -> {
            String estado = ComBoxEstado.getSelectedItem().toString();
            DefaultTableModel model = UsuarioDAO.cargarReporte(
                    "", "", estado, "Todos", ""
            );
            table1.setModel(model);
            VentanaManager.ajustarColumnas(table1);
        });

        /* ===== REGISTRAR REQUISITOS ===== */
        registrarRequisitosButton.addActionListener(e -> {
            String cedulaSolicitante = pedirCedula();
            if (cedulaSolicitante == null) return;

            if (!UsuarioDAO.verificarCedula(cedulaSolicitante)) {
                mostrarError("Usuario no encontrado");
                return;
            }

            if (!UsuarioDAO.puedeRegistrarRequisitos(cedulaSolicitante)) {
                mostrarInfo("El usuario ya tiene requisitos registrados");
                return;
            }

            String requisitos = UsuarioDAO.requisitos(cedulaSolicitante);
            dispose();
            new Requisitos(cedula, cedulaSolicitante, requisitos, usuario).setVisible(true);
        });

        /* ===== REGISTRAR EXÁMENES ===== */
        registrarExamenButton.addActionListener(e -> {
            String cedulaSolicitante = pedirCedula();
            if (cedulaSolicitante == null) return;

            if (!UsuarioDAO.verificarCedula(cedulaSolicitante)) {
                mostrarError("Usuario no encontrado");
                return;
            }

            if (!requisitosAprobados(cedulaSolicitante)) {
                mostrarInfo("El usuario aún no cumple requisitos");
                return;
            }

            String examenes = UsuarioDAO.examenes(cedulaSolicitante);
            if ("No hay datos".equals(examenes)) {
                mostrarError("El usuario no tiene registro de exámenes");
                return;
            }

            dispose();
            new Examenes(cedula, cedulaSolicitante, examenes, usuario).setVisible(true);
        });

        /* ===== VER DETALLE ===== */
        verDetalleButton.addActionListener(e -> {
            String cedulaSolicitante = pedirCedula();
            if (cedulaSolicitante == null) return;

            if (!UsuarioDAO.verificarCedula(cedulaSolicitante)) {
                mostrarError("Usuario no encontrado");
                return;
            }

            dispose();
            new DetallesDeUsuarios(usuario, cedula, cedulaSolicitante).setVisible(true);
        });

        /* ===== GENERAR LICENCIA ===== */
        generarLicenciaButton.addActionListener(e -> {
            dispose();
            new TipoDeLicencias(cedula, usuario).setVisible(true);
        });
    }

    /* ======================================================
       UTILIDADES
       ====================================================== */

    private String pedirCedula() {
        String cedula = JOptionPane.showInputDialog("Ingrese la cedula:");
        if (cedula == null || cedula.trim().isEmpty()) {
            mostrarInfo("Cancelado");
            return null;
        }
        return cedula.trim();
    }

    private boolean requisitosAprobados(String cedula) {
        String sql = "SELECT estadoRequisitos FROM requisitos WHERE cedula=?";
        try (Connection conn = Conexion_DB.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cedula);
            ResultSet rs = ps.executeQuery();
            return rs.next() && "OK".equalsIgnoreCase(rs.getString("estadoRequisitos"));

        } catch (Exception e) {
            return false;
        }
    }

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg);
    }
}
