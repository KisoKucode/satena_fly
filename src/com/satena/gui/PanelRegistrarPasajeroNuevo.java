package com.satena.gui;

import com.satena.model.Pasajero;
import com.satena.model.Vuelo;

import com.satena.dao.VueloDAO;
import com.satena.util.SeatMapUtil;
import com.satena.util.UIStyleUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;


public class PanelRegistrarPasajeroNuevo extends JPanel {
    private static final Logger logger = LoggerFactory.getLogger(PanelRegistrarPasajeroNuevo.class);
    
    private JComboBox<Vuelo> comboVuelos;
    private JTextField textNombre;
    private JTextField textApellido;
    private JTextField textIdentificacion;
    private JTextField textTelefonico;
    private JLabel labelEstado;
    private JLabel labelPlazas;
    private SeatMapPanel seatMapPanel;

    public PanelRegistrarPasajeroNuevo() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UIStyleUtil.BACKGROUND);
        
        
        JPanel panelFormulario = crearPanelFormulario();
        
        
        seatMapPanel = new SeatMapPanel();
        seatMapPanel.addSeatSelectionListener(asiento -> logger.info("Asiento seleccionado desde mapa: {}", asiento));


        cargarVuelos();
        actualizarVuelo();
        
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelFormulario, seatMapPanel);
        splitPane.setDividerLocation(0.4);
        splitPane.setResizeWeight(0.3);
        add(splitPane, BorderLayout.CENTER);
        
        
        JPanel panelInferior = crearPanelInferior();
        add(panelInferior, BorderLayout.SOUTH);
    }

    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UIStyleUtil.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        
        JLabel labelTitulo = new JLabel("Datos del Pasajero");
        labelTitulo.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, UIStyleUtil.FONT_SIZE_TITLE));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(labelTitulo, gbc);
        
        
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Vuelo:"), gbc);
        gbc.gridx = 1;
    comboVuelos = new JComboBox<>();
    comboVuelos.addActionListener(e -> actualizarVuelo());
    panel.add(comboVuelos, gbc);
        
        
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Plazas Disponibles:"), gbc);
        gbc.gridx = 1;
        labelPlazas = new JLabel("");
        labelPlazas.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.PLAIN, UIStyleUtil.FONT_SIZE_NORMAL));
        panel.add(labelPlazas, gbc);
        
        
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        textNombre = new JTextField(15);
        panel.add(textNombre, gbc);
        
        
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Apellido:"), gbc);
        gbc.gridx = 1;
        textApellido = new JTextField(15);
        panel.add(textApellido, gbc);
        
        
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(new JLabel("Identificación:"), gbc);
        gbc.gridx = 1;
        textIdentificacion = new JTextField(15);
        panel.add(textIdentificacion, gbc);
        
        
        gbc.gridx = 0;
        gbc.gridy = 6;
        panel.add(new JLabel("Teléfono:"), gbc);
        gbc.gridx = 1;
        textTelefonico = new JTextField(15);
        panel.add(textTelefonico, gbc);
        
        
        gbc.gridx = 0;
        gbc.gridy = 7;
        panel.add(new JLabel("Asiento Seleccionado:"), gbc);
        gbc.gridx = 1;
        JLabel labelAsientoInfo = new JLabel("(Seleccionar del mapa)");
        labelAsientoInfo.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.ITALIC, UIStyleUtil.FONT_SIZE_SMALL));
        labelAsientoInfo.setForeground(Color.GRAY);
        panel.add(labelAsientoInfo, gbc);
        
        
        gbc.gridy = 8;
        gbc.weighty = 1.0;
        panel.add(new JPanel(), gbc);
        
        return panel;
    }

    private JPanel crearPanelInferior() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panel.setBackground(UIStyleUtil.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        
        JButton btnRefrescar = new JButton("Refrescar");
        btnRefrescar.setPreferredSize(new Dimension(120, 35));
        btnRefrescar.setBackground(UIStyleUtil.SUCCESS_GREEN);
        btnRefrescar.setForeground(Color.WHITE);
        btnRefrescar.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, UIStyleUtil.FONT_SIZE_NORMAL));
        btnRefrescar.addActionListener(e -> {
            logger.info("Refrescando vuelos y mapa de asientos");
            cargarVuelos();
            actualizarVuelo();
        });
        panel.add(btnRefrescar);
        
        
        JButton btnRegistrar = new JButton("Registrar Pasajero");
        btnRegistrar.setPreferredSize(new Dimension(150, 35));
        UIStyleUtil.aplicarEstiloBoton(btnRegistrar, UIStyleUtil.SECONDARY_BLUE);
        btnRegistrar.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, UIStyleUtil.FONT_SIZE_NORMAL));
        btnRegistrar.addActionListener(this::registrarPasajero);
        panel.add(btnRegistrar);
        
        
        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setPreferredSize(new Dimension(120, 35));
        btnLimpiar.setBackground(UIStyleUtil.BORDER_GRAY);
        btnLimpiar.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, UIStyleUtil.FONT_SIZE_NORMAL));
        btnLimpiar.addActionListener(e -> limpiarCampos());
        panel.add(btnLimpiar);
        
        
        labelEstado = new JLabel("");
        labelEstado.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.PLAIN, UIStyleUtil.FONT_SIZE_NORMAL));
        panel.add(labelEstado);
        
        return panel;
    }

    private void cargarVuelos() {
        try {
            logger.debug("Cargando vuelos disponibles");
            comboVuelos.removeAllItems();
            VueloDAO vueloDAO = new VueloDAO();
            for (Vuelo vuelo : vueloDAO.obtenerTodos()) {
                if (!vuelo.estaLleno()) {
                    comboVuelos.addItem(vuelo);
                }
            }
            actualizarPlazasDisponibles();
            logger.debug("Vuelos cargados: {}", comboVuelos.getItemCount());
        } catch (Exception ex) {
            logger.error("Error al cargar vuelos", ex);
            mostrarError("Error al cargar vuelos: " + ex.getMessage());
        }
    }

    private void actualizarPlazasDisponibles() {
        try {
            if (comboVuelos.getItemCount() > 0) {
                Vuelo vuelo = (Vuelo) comboVuelos.getSelectedItem();
                if (vuelo != null) {
                    int plazas = vuelo.getLugaresDisponibles();
                    labelPlazas.setText(plazas + " asientos disponibles");
                    labelPlazas.setForeground(plazas > 10 ? new Color(0, 153, 0) : Color.ORANGE);
                    logger.debug("Plazas disponibles para vuelo {}: {}", vuelo.getNumeroVuelo(), plazas);
                }
            } else {
                labelPlazas.setText("No hay vuelos disponibles");
                labelPlazas.setForeground(Color.RED);
            }
        } catch (Exception ex) {
            logger.error("Error al actualizar plazas disponibles", ex);
        }
    }

    private void actualizarVuelo() {
        try {
            if (comboVuelos.getItemCount() > 0) {
                Vuelo vuelo = (Vuelo) comboVuelos.getSelectedItem();
                if (vuelo != null) {
                    logger.info("Vuelo seleccionado: {} (ID: {})", vuelo.getNumeroVuelo(), vuelo.getId());
                    
                    
                    seatMapPanel.setMapaDesdeVuelo(vuelo.getPasajeros());
                    actualizarPlazasDisponibles();
                }
            }
        } catch (Exception ex) {
            logger.error("Error al actualizar vuelo", ex);
        }
    }

    private boolean validarNombre(String nombre) {
        if (nombre.isEmpty()) {
            mostrarError("El nombre no puede estar vacío");
            return false;
        }
        if (nombre.length() < 2) {
            mostrarError("El nombre debe tener al menos 2 caracteres");
            return false;
        }
        if (!nombre.matches("^[a-záéíóúñA-ZÁÉÍÓÚÑ\\s]+$")) {
            mostrarError("El nombre solo puede contener letras y espacios");
            return false;
        }
        return true;
    }

    private boolean validarIdentificacion(String identificacion) {
        if (identificacion.isEmpty()) {
            mostrarError("La identificación no puede estar vacía");
            return false;
        }
        if (!identificacion.matches("^\\d{6,12}$")) {
            mostrarError("La identificación debe contener 6-12 dígitos");
            return false;
        }
        return true;
    }

    private boolean validarTelefonico(String telefonico) {
        if (telefonico.isEmpty()) {
            mostrarError("El número telefónico no puede estar vacío");
            return false;
        }
        if (!telefonico.matches("^[0-9+\\-\\s()]{7,20}$")) {
            mostrarError("El número telefónico es inválido (7-20 caracteres, solo dígitos y +, -, espacios, paréntesis)");
            return false;
        }
        return true;
    }

    private boolean validarAsiento(String asiento) {
        if (asiento == null || asiento.isEmpty()) {
            mostrarError("El asiento no puede estar vacío. Seleccione un asiento del mapa.");
            return false;
        }
        if (!SeatMapUtil.validarFormatoAsiento(asiento)) {
            mostrarError("El asiento tiene un formato inválido");
            return false;
        }
        return true;
    }

    private void mostrarError(String mensaje) {
        labelEstado.setText("✗ " + mensaje);
        labelEstado.setForeground(Color.RED);
        JOptionPane.showMessageDialog(this, mensaje, "Error de Validación", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarExito(String mensaje) {
        labelEstado.setText("✓ " + mensaje);
        labelEstado.setForeground(new Color(0, 153, 0));
    }

    private void registrarPasajero(ActionEvent e) {
        try {
            logger.info("Iniciando registro de pasajero");
            
            if (comboVuelos.getItemCount() == 0) {
                mostrarError("No hay vuelos disponibles");
                return;
            }
            
            Vuelo vuelo = (Vuelo) comboVuelos.getSelectedItem();
            String nombre = textNombre.getText().trim();
            String apellido = textApellido.getText().trim();
            String identificacion = textIdentificacion.getText().trim();
            String telefonico = textTelefonico.getText().trim();
            String asiento = seatMapPanel.getAsientoSeleccionado(); 
            
            logger.debug("Datos ingresados: nombre={}, apellido={}, id={}, asiento={}", 
                nombre, apellido, identificacion, asiento);
            
            
            if (!validarNombre(nombre) || !validarNombre(apellido) || 
                !validarIdentificacion(identificacion) || !validarTelefonico(telefonico) || 
                !validarAsiento(asiento)) {
                return;
            }
            
            

            Pasajero pasajero = new Pasajero(nombre, apellido, identificacion, telefonico, asiento, vuelo.getId());

            
            if (!SeatMapUtil.esAsientoDisponible(asiento, vuelo.getPasajeros())) {
                mostrarError("El asiento " + asiento + " ya está ocupado. Seleccione otro.");
                logger.warn("Intento de asignación de asiento ocupado: {}", asiento);
                return;
            }

            
            com.satena.service.PasajeroService service = new com.satena.service.PasajeroService();
            com.satena.service.RegistrationResult result = service.registerPasajero(pasajero);
            if (result.isSuccess()) {
                mostrarExito("Pasajero registrado exitosamente");
                logger.info("Pasajero registrado: {} {} - Asiento: {}", nombre, apellido, asiento);
                limpiarCampos();
                JOptionPane.showMessageDialog(this,
                        "Pasajero " + nombre + " " + apellido + " registrado en el vuelo " + vuelo.getNumeroVuelo() +
                                " - Asiento: " + asiento,
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarVuelos();
                actualizarVuelo();
            } else {
                mostrarError(result.getMessage());
                logger.warn("Fallo al registrar pasajero: {} - motivo: {}", identificacion, result.getMessage());
            }
        } catch (Exception ex) {
            logger.error("Error durante registro de pasajero", ex);
            mostrarError("Error: " + ex.getMessage());
        }
    }

    private void limpiarCampos() {
        textNombre.setText("");
        textApellido.setText("");
        textIdentificacion.setText("");
        textTelefonico.setText("");
        seatMapPanel.limpiarSeleccion();
        labelEstado.setText("");
    }
}
