package com.satena.gui;

import com.satena.model.Pasajero;
import com.satena.model.Vuelo;
import com.satena.dao.PasajeroDAO;
import com.satena.dao.VueloDAO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;


public class PanelRegistrarPasajero extends JPanel {
    private static final String FONT_NAME = "Arial";
    
    private JComboBox<Vuelo> comboVuelos;
    private JTextField textNombre;
    private JTextField textApellido;
    private JTextField textIdentificacion;
    private JTextField textTelefonico;
    private JTextField textAsiento;
    private JButton btnRegistrar;
    private JLabel labelEstado;
    private JLabel labelPlazas;

    public PanelRegistrarPasajero() {
        setLayout(new GridBagLayout());
        setBackground(new Color(240, 240, 240));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        
        JLabel labelTitulo = new JLabel("Registrar Pasajero en Vuelo");
        labelTitulo.setFont(new Font(FONT_NAME, Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(labelTitulo, gbc);

        
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        add(new JLabel("Seleccionar Vuelo:"), gbc);
        gbc.gridx = 1;
        comboVuelos = new JComboBox<>();
        add(comboVuelos, gbc);

        
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Plazas Disponibles:"), gbc);
        gbc.gridx = 1;
        labelPlazas = new JLabel("");
        labelPlazas.setFont(new Font(FONT_NAME, Font.PLAIN, 11));
        add(labelPlazas, gbc);

        
        comboVuelos.addActionListener(e -> actualizarPlazasDisponibles());
        cargarVuelos();

        
        gbc.gridx = 0;
        gbc.gridy = 3;
        add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1;
        textNombre = new JTextField(20);
        add(textNombre, gbc);

        
        gbc.gridx = 0;
        gbc.gridy = 4;
        add(new JLabel("Apellido:"), gbc);
        gbc.gridx = 1;
        textApellido = new JTextField(20);
        add(textApellido, gbc);

        
        gbc.gridx = 0;
        gbc.gridy = 5;
        add(new JLabel("Identificación:"), gbc);
        gbc.gridx = 1;
        textIdentificacion = new JTextField(20);
        add(textIdentificacion, gbc);

        
        gbc.gridx = 0;
        gbc.gridy = 6;
        add(new JLabel("Número Telefónico:"), gbc);
        gbc.gridx = 1;
        textTelefonico = new JTextField(20);
        add(textTelefonico, gbc);

        
        gbc.gridx = 0;
        gbc.gridy = 7;
        add(new JLabel("Asiento (ej: 1A):"), gbc);
        gbc.gridx = 1;
        textAsiento = new JTextField(20);
        add(textAsiento, gbc);

        
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        btnRegistrar = new JButton("Registrar Pasajero");
        btnRegistrar.setPreferredSize(new Dimension(150, 40));
        btnRegistrar.setBackground(new Color(0, 102, 204));
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setFont(new Font(FONT_NAME, Font.BOLD, 12));
        btnRegistrar.addActionListener(this::registrarPasajero);
        add(btnRegistrar, gbc);

        
        gbc.gridy = 9;
        gbc.anchor = GridBagConstraints.CENTER;
        labelEstado = new JLabel("");
        labelEstado.setFont(new Font(FONT_NAME, Font.PLAIN, 12));
        add(labelEstado, gbc);
    }

    private void cargarVuelos() {
        VueloDAO vueloDAO = new VueloDAO();
        for (Vuelo vuelo : vueloDAO.obtenerTodos()) {
            if (!vuelo.estaLleno()) {
                comboVuelos.addItem(vuelo);
            }
        }
        actualizarPlazasDisponibles();
    }

    private void actualizarPlazasDisponibles() {
        if (comboVuelos.getItemCount() > 0) {
            Vuelo vuelo = (Vuelo) comboVuelos.getSelectedItem();
            if (vuelo != null) {
                int plazas = vuelo.getLugaresDisponibles();
                labelPlazas.setText(plazas + " asientos disponibles");
                labelPlazas.setForeground(plazas > 10 ? new Color(0, 153, 0) : Color.ORANGE);
            }
        } else {
            labelPlazas.setText("No hay vuelos disponibles");
            labelPlazas.setForeground(Color.RED);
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
        if (!identificacion.matches("^[0-9]{6,12}$")) {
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
        if (asiento.isEmpty()) {
            mostrarError("El asiento no puede estar vacío");
            return false;
        }
        if (!asiento.matches("^[1-9][0-9]{0,2}[A-Z]$")) {
            mostrarError("El asiento debe tener formato válido (ej: 1A, 12B, 123C)");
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
            if (comboVuelos.getItemCount() == 0) {
                mostrarError("No hay vuelos disponibles");
                return;
            }

            Vuelo vuelo = (Vuelo) comboVuelos.getSelectedItem();
            String nombre = textNombre.getText().trim();
            String apellido = textApellido.getText().trim();
            String identificacion = textIdentificacion.getText().trim();
            String telefonico = textTelefonico.getText().trim();
            String asiento = textAsiento.getText().trim();

            
            if (!validarNombre(nombre) || !validarNombre(apellido) || 
                !validarIdentificacion(identificacion) || !validarTelefonico(telefonico) || 
                !validarAsiento(asiento)) {
                return;
            }

            
            PasajeroDAO pasajeroDAO = new PasajeroDAO();
            if (pasajeroDAO.existeIdentificacion(identificacion)) {
                mostrarError("Esta identificación ya está registrada en el sistema");
                return;
            }

            
            Pasajero pasajero = new Pasajero(nombre, apellido, identificacion, telefonico, asiento, vuelo.getId());
            
            if (pasajeroDAO.insertar(pasajero)) {
                mostrarExito("Pasajero registrado exitosamente");
                limpiarCampos();
                JOptionPane.showMessageDialog(this, "Pasajero " + nombre + " " + apellido + " registrado en el vuelo " + vuelo.getNumeroVuelo(), 
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarVuelos(); 
            } else {
                mostrarError("Error al registrar el pasajero");
            }
        } catch (Exception ex) {
            mostrarError("Error: " + ex.getMessage());
        }
    }

    private void limpiarCampos() {
        textNombre.setText("");
        textApellido.setText("");
        textIdentificacion.setText("");
        textTelefonico.setText("");
        textAsiento.setText("");
    }
}
