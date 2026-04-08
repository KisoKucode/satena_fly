package com.satena.gui;

import com.satena.model.Pasajero;
import com.satena.dao.PasajeroDAO;
import com.satena.util.ExportUtil;
import com.satena.util.UIStyleUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;


public class PanelVerPasajeros extends JPanel {
    private static final Logger logger = LoggerFactory.getLogger(PanelVerPasajeros.class);
    private static final String FONT_NAME = "Arial";
    private static final String ERROR_LABEL = "Error";
    
    private JTable tablaPasajeros;
    private DefaultTableModel modeloTabla;
    private JButton btnRefrescar;
    private JButton btnExportarCSV;
    private JTextField textBuscar;
    private JComboBox<String> combFiltro;
    private List<Pasajero> pasajerosCompletos;

    public PanelVerPasajeros() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(240, 240, 240));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        pasajerosCompletos = new ArrayList<>();

        
        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));
        panelSuperior.setBackground(new Color(240, 240, 240));
        
        JLabel labelTitulo = new JLabel("Lista de Pasajeros Registrados");
        labelTitulo.setFont(new Font(FONT_NAME, Font.BOLD, 20));
        panelSuperior.add(labelTitulo, BorderLayout.WEST);

        JPanel panelBotones = new JPanel();
        panelBotones.setBackground(new Color(240, 240, 240));
        
        btnRefrescar = new JButton("Refrescar");
        btnRefrescar.setBackground(new Color(0, 102, 153));
        btnRefrescar.setForeground(Color.WHITE);
        btnRefrescar.addActionListener(this::refrescarTabla);
        panelBotones.add(btnRefrescar);

        btnExportarCSV = new JButton("Exportar CSV");
        btnExportarCSV.setBackground(new Color(0, 153, 0));
        btnExportarCSV.setForeground(Color.WHITE);
        btnExportarCSV.addActionListener(this::exportarCSV);
        panelBotones.add(btnExportarCSV);
        
        panelSuperior.add(panelBotones, BorderLayout.EAST);
        
        
        JPanel panelBusqueda = new JPanel();
        panelBusqueda.setBackground(UIStyleUtil.BACKGROUND);
        panelBusqueda.setBorder(BorderFactory.createTitledBorder("Búsqueda y Filtro"));
        
        JLabel lblFiltrar = new JLabel("Filtrar por:");
        lblFiltrar.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, UIStyleUtil.FONT_SIZE_NORMAL));
        panelBusqueda.add(lblFiltrar);
        combFiltro = new JComboBox<>(new String[]{
            "Todos", "Por Identificación", "Por Nombre", "Por Vuelo ID"
        });
        UIStyleUtil.aplicarEstiloCombo(combFiltro);
        combFiltro.addActionListener(e -> actualizarBusqueda());
        panelBusqueda.add(combFiltro);
        
        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, UIStyleUtil.FONT_SIZE_NORMAL));
        panelBusqueda.add(lblBuscar);
        textBuscar = new JTextField(20);
        UIStyleUtil.aplicarEstiloCampo(textBuscar);
        textBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { actualizarBusqueda(); }
            public void removeUpdate(DocumentEvent e) { actualizarBusqueda(); }
            public void changedUpdate(DocumentEvent e) { actualizarBusqueda(); }
        });
        panelBusqueda.add(textBuscar);
        
        panelSuperior.add(panelBusqueda, BorderLayout.SOUTH);
        add(panelSuperior, BorderLayout.NORTH);

        
        String[] columnas = {"ID", "Nombre", "Apellido", "Identificación", "Teléfono", "Asiento", "Vuelo ID"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaPasajeros = new JTable(modeloTabla);
        tablaPasajeros.setFont(new Font(FONT_NAME, Font.PLAIN, 11));
        tablaPasajeros.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(tablaPasajeros);
        add(scrollPane, BorderLayout.CENTER);

        cargarPasajeros();
    }

    private void cargarPasajeros() {
        try {
            pasajerosCompletos.clear();
            modeloTabla.setRowCount(0);
            PasajeroDAO pasajeroDAO = new PasajeroDAO();
            
            pasajerosCompletos = pasajeroDAO.obtenerTodos();
            logger.info("Loaded {} passengers from database", pasajerosCompletos.size());
            
            actualizarTabla(pasajerosCompletos);
        } catch (Exception e) {
            logger.error("Error loading passengers", e);
            JOptionPane.showMessageDialog(this, "Error al cargar pasajeros: " + e.getMessage(), 
                ERROR_LABEL, JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarBusqueda() {
        String textoBusqueda = textBuscar.getText().trim().toLowerCase();
        String filtro = (String) combFiltro.getSelectedItem();
        
        List<Pasajero> pasajerosFiltrados = new ArrayList<>();
        
        for (Pasajero pasajero : pasajerosCompletos) {
            boolean cumpleFiltro = false;
            
            if (filtro.equals("Todos")) {
                // Si busca algo, busca en identificación o nombre. Si no busca nada, muestra todos
                if (textoBusqueda.isEmpty()) {
                    cumpleFiltro = true;
                } else {
                    cumpleFiltro = pasajero.getIdentificacion().toLowerCase().contains(textoBusqueda) ||
                                   pasajero.getNombre().toLowerCase().contains(textoBusqueda) ||
                                   pasajero.getApellido().toLowerCase().contains(textoBusqueda);
                }
            } else if (filtro.equals("Por Identificación")) {
                cumpleFiltro = pasajero.getIdentificacion().toLowerCase().contains(textoBusqueda);
            } else if (filtro.equals("Por Nombre")) {
                cumpleFiltro = (pasajero.getNombre().toLowerCase().contains(textoBusqueda) ||
                               pasajero.getApellido().toLowerCase().contains(textoBusqueda));
            } else if (filtro.equals("Por Vuelo ID")) {
                try {
                    int vueloId = Integer.parseInt(textoBusqueda);
                    cumpleFiltro = pasajero.getIdVuelo() == vueloId;
                } catch (NumberFormatException ex) {
                    cumpleFiltro = false;
                }
            }
            
            if (cumpleFiltro) {
                pasajerosFiltrados.add(pasajero);
            }
        }
        
        actualizarTabla(pasajerosFiltrados);
        logger.debug("Filtered passengers: {} results shown", pasajerosFiltrados.size());
    }

    private void actualizarTabla(List<Pasajero> pasajeros) {
        modeloTabla.setRowCount(0);
        for (Pasajero pasajero : pasajeros) {
            Object[] fila = {
                pasajero.getId(),
                pasajero.getNombre(),
                pasajero.getApellido(),
                pasajero.getIdentificacion(),
                pasajero.getNumeroTelefonico(),
                pasajero.getAsiento(),
                pasajero.getIdVuelo()
            };
            modeloTabla.addRow(fila);
        }
    }

    private void refrescarTabla(ActionEvent e) {
        logger.debug("Refreshing passengers table");
        textBuscar.setText("");
        combFiltro.setSelectedIndex(0);
        cargarPasajeros();
    }

    private void exportarCSV(ActionEvent e) {
        try {
            String archivo = ExportUtil.exportarPasajerosCSV(pasajerosCompletos);
            
            if (archivo != null) {
                JOptionPane.showMessageDialog(this, 
                    "Pasajeros exportados exitosamente a:\n" + archivo, 
                    "Exportación Exitosa", JOptionPane.INFORMATION_MESSAGE);
                logger.info("Passengers exported successfully to {}", archivo);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Error al exportar pasajeros", 
                    ERROR_LABEL, JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            logger.error("Error exporting passengers", ex);
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), 
                ERROR_LABEL, JOptionPane.ERROR_MESSAGE);
        }
    }
}
