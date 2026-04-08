package com.satena.util;

import java.awt.*;

public class UIStyleUtil {
    
    private UIStyleUtil() {
        
    }

    
    public static final Color PRIMARY_BLUE = new Color(0, 51, 102);      
    public static final Color SECONDARY_BLUE = new Color(0, 102, 204);   
    public static final Color ACCENT_GOLD = new Color(255, 184, 28);     
    public static final Color SUCCESS_GREEN = new Color(34, 139, 34);    
    public static final Color ERROR_RED = new Color(220, 20, 60);        
    public static final Color BACKGROUND = new Color(245, 248, 252);     
    public static final Color TEXT_DARK = new Color(33, 47, 61);         
    public static final Color BORDER_GRAY = new Color(200, 210, 220);    
    public static final Color HOVER_LIGHT = new Color(230, 240, 250);    

    
    public static final String FONT_FAMILY = "Segoe UI";
    public static final int FONT_SIZE_TITLE = 16;
    public static final int FONT_SIZE_SUBTITLE = 12;
    public static final int FONT_SIZE_NORMAL = 11;
    public static final int FONT_SIZE_SMALL = 10;

    
    public static void aplicarEstiloBoton(javax.swing.JButton btn, Color colorFondo) {
        btn.setForeground(Color.WHITE);
        btn.setBackground(colorFondo);
        btn.setFont(new Font(FONT_FAMILY, Font.BOLD, FONT_SIZE_NORMAL));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(colorFondo.brighter());
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(colorFondo);
            }
        });
    }

    
    public static void aplicarEstiloPanelTitulo(javax.swing.JLabel label) {
        label.setFont(new Font(FONT_FAMILY, Font.BOLD, FONT_SIZE_TITLE));
        label.setForeground(PRIMARY_BLUE);
    }

    
    public static void aplicarEstiloSubtitulo(javax.swing.JLabel label) {
        label.setFont(new Font(FONT_FAMILY, Font.PLAIN, FONT_SIZE_SUBTITLE));
        label.setForeground(TEXT_DARK);
    }

    
    public static void aplicarEstiloCampo(javax.swing.JTextField field) {
        field.setFont(new Font(FONT_FAMILY, Font.PLAIN, FONT_SIZE_NORMAL));
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT_DARK);
        field.setCaretColor(SECONDARY_BLUE);
        field.setBorder(javax.swing.BorderFactory.createCompoundBorder(
            javax.swing.BorderFactory.createLineBorder(BORDER_GRAY, 1),
            javax.swing.BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
    }

    
    public static void aplicarEstiloCombo(javax.swing.JComboBox<?> combo) {
        combo.setFont(new Font(FONT_FAMILY, Font.PLAIN, FONT_SIZE_NORMAL));
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_DARK);
    }
}
