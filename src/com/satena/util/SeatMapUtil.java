package com.satena.util;

import com.satena.model.Pasajero;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class SeatMapUtil {
    private static final Logger logger = LoggerFactory.getLogger(SeatMapUtil.class);
    
    
    public static final int ROWS = 12;
    public static final int COLS = 6;
    public static final String[] SEAT_LETTERS = {"A", "B", "C", "D", "E", "F"};
    
    private SeatMapUtil() {
        
    }
    
    
    public static boolean[][] generarMapaAsientos(List<Pasajero> pasajeros) {
        boolean[][] mapa = new boolean[ROWS][COLS];
        
        
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                mapa[i][j] = true;
            }
        }
        
        
        Set<String> asientosOcupados = obtenerAsientosOcupados(pasajeros);
        for (String asiento : asientosOcupados) {
            int[] posicion = parsearAsiento(asiento);
            if (posicion != null && posicion[0] < ROWS && posicion[1] < COLS) {
                mapa[posicion[0]][posicion[1]] = false;
            }
        }
        
        return mapa;
    }
    
    
    public static Set<String> obtenerAsientosOcupados(List<Pasajero> pasajeros) {
        Set<String> asientosOcupados = new HashSet<>();
        for (Pasajero pasajero : pasajeros) {
            asientosOcupados.add(pasajero.getAsiento());
        }
        return asientosOcupados;
    }
    
    
    public static boolean esAsientoDisponible(String asiento, List<Pasajero> pasajeros) {
        
        if (!validarFormatoAsiento(asiento)) {
            return false;
        }
        
        
        Set<String> asientosOcupados = obtenerAsientosOcupados(pasajeros);
        return !asientosOcupados.contains(asiento);
    }
    
    
    public static boolean validarFormatoAsiento(String asiento) {
        if (asiento == null || asiento.isEmpty()) {
            return false;
        }
        
        if (!asiento.matches("^[1-9][0-9]{0,2}[A-F]$")) {
            return false;
        }
        
        int fila = Integer.parseInt(asiento.replaceAll("[A-F]", "")) - 1;
        return fila >= 0 && fila < ROWS;
    }
    
    
    public static int[] parsearAsiento(String asiento) {
        try {
            if (!validarFormatoAsiento(asiento)) {
                return null;
            }
            
            String numero = asiento.replaceAll("[A-F]", "");
            String letra = asiento.replaceAll("[0-9]", "");
            
            int fila = Integer.parseInt(numero) - 1;
            int columna = obtenerColumnaDelLetra(letra);
            
            if (columna >= 0) {
                return new int[]{fila, columna};
            }
        } catch (NumberFormatException e) {
            logger.error("Error parseando asiento: {}", asiento, e);
        }
        
        return null;
    }
    
    
    public static int obtenerColumnaDelLetra(String letra) {
        for (int i = 0; i < SEAT_LETTERS.length; i++) {
            if (SEAT_LETTERS[i].equals(letra)) {
                return i;
            }
        }
        return -1;
    }
    
    
    public static String coordenadaAAsiento(int fila, int columna) {
        if (fila >= 0 && fila < ROWS && columna >= 0 && columna < COLS) {
            return (fila + 1) + SEAT_LETTERS[columna];
        }
        return null;
    }
    
    
    public static double calcularPorcentajeOcupacion(List<Pasajero> pasajeros) {
        int totalAsientos = ROWS * COLS;
        int ocupados = pasajeros.size();
        return (ocupados * 100.0) / totalAsientos;
    }
    
    
    public static boolean validarAsientoUnico(String asiento, List<Pasajero> pasajeros) {
        for (Pasajero p : pasajeros) {
            if (p.getAsiento().equalsIgnoreCase(asiento)) {
                return false; 
            }
        }
        return true; 
    }
}
