package com.satena.gui;

import com.satena.util.UIStyleUtil;
import javax.swing.*;
import java.awt.*;


public class VentanaPrincipal extends JFrame {
    public VentanaPrincipal() {
        setTitle("SATENA - Sistema de Gestión de Vuelos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setResizable(false);

        
        JPanel panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new BorderLayout());
        panelPrincipal.setBackground(UIStyleUtil.BACKGROUND);

        
        JPanel panelEncabezado = new JPanel();
        panelEncabezado.setBackground(UIStyleUtil.PRIMARY_BLUE);
        panelEncabezado.setPreferredSize(new Dimension(1000, 100));
        panelEncabezado.setLayout(new BorderLayout());
        panelEncabezado.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        JLabel labelTitulo = new JLabel("SATENA - Sistema de Gestión de Vuelos");
        labelTitulo.setForeground(Color.WHITE);
        labelTitulo.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, 28));
        
        JLabel labelSubtitulo = new JLabel("Aerolínea Nacional Colombiana");
        labelSubtitulo.setForeground(UIStyleUtil.ACCENT_GOLD);
        labelSubtitulo.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.ITALIC, 12));
        
        JPanel panelTitulos = new JPanel(new GridLayout(2, 1));
        panelTitulos.setBackground(UIStyleUtil.PRIMARY_BLUE);
        panelTitulos.add(labelTitulo);
        panelTitulos.add(labelSubtitulo);
        
        panelEncabezado.add(panelTitulos, BorderLayout.WEST);

        
        JTabbedPane pestañas = new JTabbedPane();
        pestañas.setFont(new Font(UIStyleUtil.FONT_FAMILY, Font.BOLD, 12));
        pestañas.setBackground(UIStyleUtil.BACKGROUND);
        pestañas.setForeground(UIStyleUtil.TEXT_DARK);

        
        pestañas.addTab("Crear Vuelo", new PanelCrearVuelo());

        
        pestañas.addTab("Registrar Pasajero", new PanelRegistrarPasajeroNuevo());

        
        pestañas.addTab("Ver Vuelos", new PanelVerVuelos());

        
        pestañas.addTab("Ver Pasajeros", new PanelVerPasajeros());

        panelPrincipal.add(panelEncabezado, BorderLayout.NORTH);
        panelPrincipal.add(pestañas, BorderLayout.CENTER);

        add(panelPrincipal);
        
        setVisible(true);
        try {
            
            setExtendedState(java.awt.Frame.NORMAL);
            toFront();
            
            setAlwaysOnTop(true);
            setAlwaysOnTop(false);
            requestFocus();
        } catch (Exception ex) {
            
            JOptionPane.showMessageDialog(this, "Advertencia: no se pudo forzar la ventana al frente: " + ex.getMessage(), "Advertencia", JOptionPane.WARNING_MESSAGE);
        }

        
        Rectangle bounds = getBounds();
        System.out.println("[UI] Ventana visible=" + isVisible() + ", estadoExtended=" + getExtendedState() + ", bounds=" + bounds);
    }
}
