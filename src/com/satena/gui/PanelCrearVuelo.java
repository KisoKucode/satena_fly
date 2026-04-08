package com.satena.gui;

import com.satena.model.Vuelo;
import com.satena.model.Destino;
import com.satena.dao.DestinoDAO;
import com.satena.dao.VueloDAO;
import com.satena.util.UIStyleUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDateTime;


public class PanelCrearVuelo extends JPanel {
    
    private JTextField textNumeroVuelo;
    private JComboBox<Destino> comboDestinos;
    private JSpinner spinnerFecha;
    private JSpinner spinnerHora;
    private JSpinner spinnerCapacidad;
    private JButton btnCrear;
    private JLabel labelEstado;

    public PanelCrearVuelo() {
        setLayout(new GridBagLayout());
        setBackground(UIStyleUtil.BACKGROUND);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 20, 15, 20);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        
        JLabel labelTitulo = new JLabel("Crear Nuevo Vuelo");
        labelTitulo.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, UIStyleUtil.FONT_SIZE_TITLE));
        UIStyleUtil.aplicarEstiloPanelTitulo(labelTitulo);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 20, 20, 20);
        add(labelTitulo, gbc);

        gbc.insets = new Insets(10, 20, 10, 20);
        
        // Número de Vuelo
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        JLabel lblNumero = new JLabel("Número de Vuelo:");
        lblNumero.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, UIStyleUtil.FONT_SIZE_NORMAL));
        lblNumero.setForeground(UIStyleUtil.TEXT_DARK);
        add(lblNumero, gbc);
        gbc.gridx = 1;
        textNumeroVuelo = new JTextField(20);
        UIStyleUtil.aplicarEstiloCampo(textNumeroVuelo);
        add(textNumeroVuelo, gbc);

        
        // Destino
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel lblDestino = new JLabel("Destino:");
        lblDestino.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, UIStyleUtil.FONT_SIZE_NORMAL));
        lblDestino.setForeground(UIStyleUtil.TEXT_DARK);
        add(lblDestino, gbc);
        gbc.gridx = 1;
        comboDestinos = new JComboBox<>();
        UIStyleUtil.aplicarEstiloCombo(comboDestinos);
        cargarDestinos();
        add(comboDestinos, gbc);

        
        // Fecha
        gbc.gridx = 0;
        gbc.gridy = 3;
        JLabel lblFecha = new JLabel("Fecha:");
        lblFecha.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, UIStyleUtil.FONT_SIZE_NORMAL));
        lblFecha.setForeground(UIStyleUtil.TEXT_DARK);
        add(lblFecha, gbc);
        gbc.gridx = 1;
        spinnerFecha = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(spinnerFecha, "yyyy-MM-dd");
        spinnerFecha.setEditor(dateEditor);
        add(spinnerFecha, gbc);

        
        // Hora
        gbc.gridx = 0;
        gbc.gridy = 4;
        JLabel lblHora = new JLabel("Hora (HH:mm):");
        lblHora.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, UIStyleUtil.FONT_SIZE_NORMAL));
        lblHora.setForeground(UIStyleUtil.TEXT_DARK);
        add(lblHora, gbc);
        gbc.gridx = 1;
        spinnerHora = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(spinnerHora, "HH:mm");
        spinnerHora.setEditor(timeEditor);
        add(spinnerHora, gbc);

        
        // Capacidad
        gbc.gridx = 0;
        gbc.gridy = 5;
        JLabel lblCapacidad = new JLabel("Capacidad de Pasajeros:");
        lblCapacidad.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, UIStyleUtil.FONT_SIZE_NORMAL));
        lblCapacidad.setForeground(UIStyleUtil.TEXT_DARK);
        add(lblCapacidad, gbc);
        gbc.gridx = 1;
        spinnerCapacidad = new JSpinner(new SpinnerNumberModel(72, 10, 500, 1));
        add(spinnerCapacidad, gbc);

        
        // Botón crear
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(25, 20, 15, 20);
        btnCrear = new JButton("Crear Vuelo");
        btnCrear.setPreferredSize(new Dimension(180, 45));
        UIStyleUtil.aplicarEstiloBoton(btnCrear, UIStyleUtil.SUCCESS_GREEN);
        btnCrear.addActionListener(this::crearVuelo);
        add(btnCrear, gbc);

        
        // Label de estado
        gbc.gridy = 7;
        gbc.anchor = GridBagConstraints.CENTER;
        labelEstado = new JLabel("");
        labelEstado.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.PLAIN, UIStyleUtil.FONT_SIZE_NORMAL));
        add(labelEstado, gbc);
    }

    private void cargarDestinos() {
        DestinoDAO destinoDAO = new DestinoDAO();
        for (Destino destino : destinoDAO.obtenerTodos()) {
            comboDestinos.addItem(destino);
        }
    }

    private boolean validarNumeroVuelo(String numeroVuelo) {
        if (numeroVuelo.isEmpty()) {
            mostrarError("El número de vuelo no puede estar vacío");
            return false;
        }
        if (!numeroVuelo.matches("^[A-Z0-9]{2,6}$")) {
            mostrarError("El número de vuelo debe contener 2-6 caracteres alfanuméricos en mayúsculas (ej: SA123)");
            return false;
        }
        return true;
    }

    private void mostrarError(String mensaje) {
        labelEstado.setText("✗ " + mensaje);
        labelEstado.setForeground(UIStyleUtil.ERROR_RED);
        JOptionPane.showMessageDialog(this, mensaje, "Error de Validación", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarExito(String mensaje) {
        labelEstado.setText("✓ " + mensaje);
        labelEstado.setForeground(UIStyleUtil.SUCCESS_GREEN);
    }

    private void crearVuelo(ActionEvent e) {
        try {
            String numeroVuelo = textNumeroVuelo.getText().trim();
            
            
            if (!validarNumeroVuelo(numeroVuelo)) {
                return;
            }

            Destino destino = (Destino) comboDestinos.getSelectedItem();
            if (destino == null) {
                mostrarError("Debe seleccionar un destino");
                return;
            }

            
            java.util.Date fechaDate = (java.util.Date) spinnerFecha.getValue();
            java.util.Date horaDate = (java.util.Date) spinnerHora.getValue();
            
            
            java.time.Instant fechaInstant = fechaDate.toInstant();
            java.time.ZonedDateTime fechaZDT = fechaInstant.atZone(java.time.ZoneId.systemDefault());
            LocalDateTime fechaHora = fechaZDT.toLocalDateTime();

            java.time.Instant horaInstant = horaDate.toInstant();
            java.time.ZonedDateTime horaZDT = horaInstant.atZone(java.time.ZoneId.systemDefault());
            LocalDateTime horaLDT = horaZDT.toLocalDateTime();

            
            LocalDateTime fechaHoraFinal = LocalDateTime.of(fechaHora.toLocalDate(), horaLDT.toLocalTime());

            
            if (fechaHoraFinal.isBefore(LocalDateTime.now())) {
                mostrarError("La fecha y hora del vuelo deben ser en el futuro");
                return;
            }

            int capacidad = (Integer) spinnerCapacidad.getValue();

            
            Vuelo vuelo = new Vuelo(numeroVuelo, destino, fechaHoraFinal, capacidad);
            VueloDAO vueloDAO = new VueloDAO();
            
            if (vueloDAO.insertar(vuelo)) {
                mostrarExito("Vuelo creado exitosamente");
                limpiarCampos();
                JOptionPane.showMessageDialog(this, "Vuelo " + numeroVuelo + " creado exitosamente", 
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            } else {
                mostrarError("Error al crear el vuelo");
            }
        } catch (Exception ex) {
            mostrarError("Error: " + ex.getMessage());
        }
    }

    private void limpiarCampos() {
        textNumeroVuelo.setText("");
        spinnerFecha.setValue(new java.util.Date());
        spinnerHora.setValue(new java.util.Date());
        spinnerCapacidad.setValue(100);
    }
}
