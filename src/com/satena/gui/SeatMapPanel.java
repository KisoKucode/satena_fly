package com.satena.gui;

import com.satena.model.Pasajero;
import com.satena.util.SeatMapUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.awt.*;

import java.util.ArrayList;
import java.util.List;


public class SeatMapPanel extends JPanel {
    private static final Logger logger = LoggerFactory.getLogger(SeatMapPanel.class);
    
    private boolean[][] mapaAsientos; 
    private String asientoSeleccionado = null;
    private List<SeatSelectionListener> listeners = new ArrayList<>();
    private JLabel labelAsientoSeleccionado = new JLabel();
    private static final String SELECTED_LABEL_PREFIX = "Asiento seleccionado: ";
    private static final String FONT_NAME = "Arial";
    private static final Dimension BUTTON_SIZE = new Dimension(35, 35);
    
    public SeatMapPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(240, 240, 240));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        
        JPanel panelInfo = crearPanelInformacion();
        add(panelInfo, BorderLayout.NORTH);
        
        
        JPanel panelMapa = crearPanelMapaAsientos();
        add(panelMapa, BorderLayout.CENTER);
        
        
        add(crearPanelSeleccion(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelSeleccion() {
        JPanel panelSeleccion = new JPanel();
        panelSeleccion.setLayout(new FlowLayout(FlowLayout.CENTER));
    labelAsientoSeleccionado.setText(SELECTED_LABEL_PREFIX + (asientoSeleccionado == null ? "Ninguno" : asientoSeleccionado));
    labelAsientoSeleccionado.setFont(new Font(FONT_NAME, Font.BOLD, 12));
        panelSeleccion.add(labelAsientoSeleccionado);
        return panelSeleccion;
    }
    
    
    private JPanel crearPanelInformacion() {
        JPanel panel = new JPanel();
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 5));
        panel.setBackground(new Color(240, 240, 240));
        
        
        JButton btnDisponible = new JButton(" ");
        btnDisponible.setBackground(new Color(144, 238, 144)); 
        btnDisponible.setForeground(new Color(144, 238, 144));
        btnDisponible.setEnabled(false);
        btnDisponible.setPreferredSize(new Dimension(20, 20));
        
        JButton btnOcupado = new JButton(" ");
        btnOcupado.setBackground(new Color(255, 99, 71)); 
        btnOcupado.setForeground(new Color(255, 99, 71));
        btnOcupado.setEnabled(false);
        btnOcupado.setPreferredSize(new Dimension(20, 20));
        
        JButton btnSeleccionado = new JButton(" ");
        btnSeleccionado.setBackground(new Color(30, 144, 255)); 
        btnSeleccionado.setForeground(new Color(30, 144, 255));
        btnSeleccionado.setEnabled(false);
        btnSeleccionado.setPreferredSize(new Dimension(20, 20));
        
        panel.add(new JLabel("Leyenda:"));
        panel.add(btnDisponible);
        panel.add(new JLabel("Disponible"));
        panel.add(btnOcupado);
        panel.add(new JLabel("Ocupado"));
        panel.add(btnSeleccionado);
        panel.add(new JLabel("Seleccionado"));
        
        return panel;
    }
    
    
    private JPanel crearPanelMapaAsientos() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(new Color(240, 240, 240));
        
        if (mapaAsientos == null) {
            mapaAsientos = new boolean[SeatMapUtil.ROWS][SeatMapUtil.COLS];
            for (int i = 0; i < SeatMapUtil.ROWS; i++) {
                for (int j = 0; j < SeatMapUtil.COLS; j++) {
                    mapaAsientos[i][j] = true;
                }
            }
        }
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 2, 2, 2);
        
        
        for (int j = 0; j < SeatMapUtil.COLS; j++) {
            gbc.gridx = j + 1;
            gbc.gridy = 0;
            JLabel label = new JLabel(SeatMapUtil.SEAT_LETTERS[j]);
            label.setFont(new Font(FONT_NAME, Font.BOLD, 11));
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setPreferredSize(new Dimension(35, 20));
            panel.add(label, gbc);
        }
        
        
        for (int i = 0; i < SeatMapUtil.ROWS; i++) {
            
            gbc.gridx = 0;
            gbc.gridy = i + 1;
            JLabel labelFila = new JLabel(String.valueOf(i + 1));
            labelFila.setFont(new Font(FONT_NAME, Font.BOLD, 11));
            labelFila.setHorizontalAlignment(SwingConstants.CENTER);
            labelFila.setPreferredSize(new Dimension(35, 35));
            panel.add(labelFila, gbc);
            
            
            for (int j = 0; j < SeatMapUtil.COLS; j++) {
                gbc.gridx = j + 1;
                gbc.gridy = i + 1;
                
                final int fila = i;
                final int columna = j;
                final String asiento = SeatMapUtil.coordenadaAAsiento(i, j);
                
                JButton boton = new JButton(asiento);
                boton.setPreferredSize(BUTTON_SIZE);
                boton.setFont(new Font(FONT_NAME, Font.PLAIN, 10));
                boton.setFocusPainted(false);
                
                
                actualizarColorBoton(boton, mapaAsientos[i][j], asiento);
                
                
                boton.addActionListener(e -> seleccionarAsiento(asiento, mapaAsientos[fila][columna]));
                
                panel.add(boton, gbc);
            }
        }
        
        
        JScrollPane scroll = new JScrollPane(panel);
    scroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    scroll.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getViewport().setBackground(new Color(240, 240, 240));
        
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(scroll, BorderLayout.CENTER);
        return contenedor;
    }
    
    
    private void actualizarColorBoton(JButton boton, boolean disponible, String asiento) {
        if (asiento != null && asiento.equals(asientoSeleccionado)) {
            boton.setBackground(new Color(30, 144, 255)); 
            boton.setForeground(Color.WHITE);
            boton.setOpaque(true);
            boton.setBorderPainted(true);
        } else if (disponible) {
            boton.setBackground(new Color(144, 238, 144)); 
            boton.setForeground(Color.BLACK);
            boton.setOpaque(true);
            boton.setBorderPainted(true);
        } else {
            boton.setBackground(new Color(255, 99, 71)); 
            boton.setForeground(Color.WHITE);
            boton.setOpaque(true);
            boton.setBorderPainted(true);
            boton.setEnabled(false);
        }
    }
    
    
    private void seleccionarAsiento(String asiento, boolean disponible) {
        if (!disponible) {
            JOptionPane.showMessageDialog(this,
                "El asiento " + asiento + " ya está ocupado.",
                "Asiento Ocupado",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        logger.info("Asiento seleccionado: {}", asiento);
        asientoSeleccionado = asiento;
    labelAsientoSeleccionado.setText(SELECTED_LABEL_PREFIX + asiento);

        repaint();

        for (SeatSelectionListener listener : listeners) {
            try {
                listener.asientoSeleccionado(asiento);
            } catch (Exception ex) {
                logger.warn("Listener error al notificar asiento seleccionado", ex);
            }
        }
    }
    
    
    public void setMapaAsientos(boolean[][] mapa) {
        this.mapaAsientos = mapa;
        
        String preservado = asientoSeleccionado;
        removeAll();
        add(crearPanelInformacion(), BorderLayout.NORTH);
        
        asientoSeleccionado = preservado;
        add(crearPanelMapaAsientos(), BorderLayout.CENTER);
        
        if (asientoSeleccionado != null) {
            int[] pos = SeatMapUtil.parsearAsiento(asientoSeleccionado);
            if (pos == null || pos[0] < 0 || pos[0] >= mapaAsientos.length || pos[1] < 0 || pos[1] >= mapaAsientos[0].length || !mapaAsientos[pos[0]][pos[1]]) {
                asientoSeleccionado = null;
            }
        }
    labelAsientoSeleccionado.setText(SELECTED_LABEL_PREFIX + (asientoSeleccionado == null ? "Ninguno" : asientoSeleccionado));
        revalidate();
        repaint();
    }
    
    
    public void setMapaDesdeVuelo(List<Pasajero> pasajeros) {
        boolean[][] mapa = SeatMapUtil.generarMapaAsientos(pasajeros);
        setMapaAsientos(mapa);
    }
    
    
    public String getAsientoSeleccionado() {
        return asientoSeleccionado;
    }
    
    
    public void limpiarSeleccion() {
        asientoSeleccionado = null;
        labelAsientoSeleccionado.setText("Asiento seleccionado: Ninguno");
        repaint();
    }
    
    
    public void addSeatSelectionListener(SeatSelectionListener listener) {
        listeners.add(listener);
    }
    
    
    public interface SeatSelectionListener {
        void asientoSeleccionado(String asiento);
    }
}
