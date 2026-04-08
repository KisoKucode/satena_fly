package com.satena.gui;

import com.satena.model.Vuelo;
import com.satena.dao.VueloDAO;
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


public class PanelVerVuelos extends JPanel {
    private static final Logger logger = LoggerFactory.getLogger(PanelVerVuelos.class);
    private static final String FONT_NAME = "Arial";
    private static final String ERROR_LABEL = "Error";
    
    private JTable tablaVuelos;
    private DefaultTableModel modeloTabla;
    private JButton btnRefrescar;
    private JButton btnExportarCSV;
    private JButton btnExportarReporte;
    private JTextField textBuscar;
    private JComboBox<String> combFiltro;
    private List<Vuelo> vuelosCompletos;

    public PanelVerVuelos() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(240, 240, 240));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        vuelosCompletos = new ArrayList<>();

        
        JPanel panelSuperior = new JPanel(new BorderLayout(10, 10));
        panelSuperior.setBackground(new Color(240, 240, 240));
        
        JLabel labelTitulo = new JLabel("Lista de Vuelos");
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

        btnExportarReporte = new JButton("Reporte Destinos");
        btnExportarReporte.setBackground(new Color(153, 102, 0));
        btnExportarReporte.setForeground(Color.WHITE);
        btnExportarReporte.addActionListener(this::exportarReporte);
        panelBotones.add(btnExportarReporte);
        
        panelSuperior.add(panelBotones, BorderLayout.EAST);
        
        
        JPanel panelBusqueda = new JPanel();
        panelBusqueda.setBackground(UIStyleUtil.BACKGROUND);
        panelBusqueda.setBorder(BorderFactory.createTitledBorder("Búsqueda y Filtro"));
        
        JLabel lblFiltrar = new JLabel("Filtrar por:");
        lblFiltrar.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, UIStyleUtil.FONT_SIZE_NORMAL));
        panelBusqueda.add(lblFiltrar);
        combFiltro = new JComboBox<>(new String[]{
            "Todos", "Por Número de Vuelo", "Por Destino", "Por Capacidad Disponible"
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

        
        String[] columnas = {"ID", "Número de Vuelo", "Destino", "Fecha y Hora", "Capacidad", "Pasajeros", "Disponibles"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaVuelos = new JTable(modeloTabla);
        tablaVuelos.setFont(new Font(FONT_NAME, Font.PLAIN, 11));
        tablaVuelos.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(tablaVuelos);
        add(scrollPane, BorderLayout.CENTER);

        cargarVuelos();
    }

    private void cargarVuelos() {
        try {
            vuelosCompletos.clear();
            modeloTabla.setRowCount(0);
            VueloDAO vueloDAO = new VueloDAO();
            
            vuelosCompletos = vueloDAO.obtenerTodos();
            logger.info("Loaded {} flights from database", vuelosCompletos.size());
            
            actualizarTabla(vuelosCompletos);
        } catch (Exception e) {
            logger.error("Error loading flights", e);
            JOptionPane.showMessageDialog(this, "Error al cargar vuelos: " + e.getMessage(), 
                ERROR_LABEL, JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarBusqueda() {
        String textoBusqueda = textBuscar.getText().trim().toLowerCase();
        String filtro = (String) combFiltro.getSelectedItem();
        
        List<Vuelo> vuelosFiltrados = new ArrayList<>();
        
        for (Vuelo vuelo : vuelosCompletos) {
            boolean cumpleFiltro = false;
            
            if (filtro.equals("Todos")) {
                // Si busca algo, busca en número de vuelo o destino. Si no busca nada, muestra todos
                if (textoBusqueda.isEmpty()) {
                    cumpleFiltro = true;
                } else {
                    cumpleFiltro = vuelo.getNumeroVuelo().toLowerCase().contains(textoBusqueda) ||
                                   vuelo.getDestino().getNombre().toLowerCase().contains(textoBusqueda);
                }
            } else if (filtro.equals("Por Número de Vuelo")) {
                cumpleFiltro = vuelo.getNumeroVuelo().toLowerCase().contains(textoBusqueda);
            } else if (filtro.equals("Por Destino")) {
                cumpleFiltro = vuelo.getDestino().getNombre().toLowerCase().contains(textoBusqueda);
            } else if (filtro.equals("Por Capacidad Disponible")) {
                try {
                    int capacidadBuscada = Integer.parseInt(textoBusqueda);
                    cumpleFiltro = vuelo.getLugaresDisponibles() >= capacidadBuscada;
                } catch (NumberFormatException ex) {
                    cumpleFiltro = false;
                }
            }
            
            if (cumpleFiltro) {
                vuelosFiltrados.add(vuelo);
            }
        }
        
        actualizarTabla(vuelosFiltrados);
        logger.debug("Filtered flights: {} results shown", vuelosFiltrados.size());
    }

    private void actualizarTabla(List<Vuelo> vuelos) {
        modeloTabla.setRowCount(0);
        for (Vuelo vuelo : vuelos) {
            Object[] fila = {
                vuelo.getId(),
                vuelo.getNumeroVuelo(),
                vuelo.getDestino().getNombre(),
                vuelo.getFechaHora(),
                vuelo.getCapacidad(),
                vuelo.getPasajeros().size(),
                vuelo.getLugaresDisponibles()
            };
            modeloTabla.addRow(fila);
        }
    }

    private void refrescarTabla(ActionEvent e) {
        logger.debug("Refreshing flights table");
        textBuscar.setText("");
        combFiltro.setSelectedIndex(0);
        cargarVuelos();
    }

    private void exportarCSV(ActionEvent e) {
        try {
            String archivo = ExportUtil.exportarVuelosCSV(vuelosCompletos);
            
            if (archivo != null) {
                JOptionPane.showMessageDialog(this, 
                    "Vuelos exportados exitosamente a:\n" + archivo, 
                    "Exportación Exitosa", JOptionPane.INFORMATION_MESSAGE);
                logger.info("Flights exported successfully to {}", archivo);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Error al exportar vuelos", 
                    ERROR_LABEL, JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            logger.error("Error exporting flights", ex);
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), 
                ERROR_LABEL, JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportarReporte(ActionEvent e) {
        try {
            String archivo = ExportUtil.exportarReportePorDestino(vuelosCompletos);
            
            if (archivo != null) {
                JOptionPane.showMessageDialog(this, 
                    "Reporte de destinos exportado exitosamente a:\n" + archivo, 
                    "Exportación Exitosa", JOptionPane.INFORMATION_MESSAGE);
                logger.info("Destination report exported successfully to {}", archivo);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Error al exportar reporte", 
                    ERROR_LABEL, JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            logger.error("Error exporting destination report", ex);
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), 
                ERROR_LABEL, JOptionPane.ERROR_MESSAGE);
        }
    }
}
