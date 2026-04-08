package com.satena.util;

import com.satena.model.Pasajero;
import com.satena.model.Vuelo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;


public class ExportUtil {
    private static final Logger logger = LoggerFactory.getLogger(ExportUtil.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmmss");

    private ExportUtil() {
        
    }

    
    public static String exportarVuelosCSV(List<Vuelo> vuelos) {
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        String filename = "vuelos_" + timestamp + ".csv";
        
        try (FileWriter writer = new FileWriter(new File(filename))) {
            
            writer.append("ID,Número de Vuelo,Destino,País,Ciudad,Fecha y Hora,Capacidad,Pasajeros Registrados,Lugares Disponibles\n");
            
            
            for (Vuelo vuelo : vuelos) {
                writer.append(String.valueOf(vuelo.getId())).append(",");
                writer.append(escaparCSV(vuelo.getNumeroVuelo())).append(",");
                writer.append(escaparCSV(vuelo.getDestino().getNombre())).append(",");
                writer.append(escaparCSV(vuelo.getDestino().getPais())).append(",");
                writer.append(escaparCSV(vuelo.getDestino().getCiudad())).append(",");
                writer.append(escaparCSV(vuelo.getFechaHora().toString())).append(",");
                writer.append(String.valueOf(vuelo.getCapacidad())).append(",");
                writer.append(String.valueOf(vuelo.getPasajeros().size())).append(",");
                writer.append(String.valueOf(vuelo.getLugaresDisponibles())).append("\n");
            }
            
            writer.flush();
            logger.info("Vuelos exportados a CSV: {}", filename);
            return filename;
        } catch (IOException e) {
            logger.error("Error exportando vuelos a CSV", e);
            return null;
        }
    }

    
    public static String exportarPasajerosCSV(List<Pasajero> pasajeros) {
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        String filename = "pasajeros_" + timestamp + ".csv";
        
        try (FileWriter writer = new FileWriter(new File(filename))) {
            
            writer.append("ID,Nombre,Apellido,Identificación,Número Telefónico,Asiento,ID Vuelo,Fecha Registro\n");
            
            
            for (Pasajero pasajero : pasajeros) {
                writer.append(String.valueOf(pasajero.getId())).append(",");
                writer.append(escaparCSV(pasajero.getNombre())).append(",");
                writer.append(escaparCSV(pasajero.getApellido())).append(",");
                writer.append(escaparCSV(pasajero.getIdentificacion())).append(",");
                writer.append(escaparCSV(pasajero.getNumeroTelefonico())).append(",");
                writer.append(escaparCSV(pasajero.getAsiento())).append(",");
                writer.append(String.valueOf(pasajero.getIdVuelo())).append(",");
                writer.append(escaparCSV("2024-11-11")).append("\n"); 
            }
            
            writer.flush();
            logger.info("Pasajeros exportados a CSV: {}", filename);
            return filename;
        } catch (IOException e) {
            logger.error("Error exportando pasajeros a CSV", e);
            return null;
        }
    }

    
    public static String exportarReportePorDestino(List<Vuelo> vuelos) {
        String timestamp = LocalDateTime.now().format(DATE_FORMATTER);
        String filename = "reporte_destinos_" + timestamp + ".csv";
        
        try (FileWriter writer = new FileWriter(new File(filename))) {
            
            writer.append("Destino,Total Vuelos,Pasajeros Registrados,Capacidad Total,Ocupación (%)\n");
            
            
            vuelos.stream()
                    .collect(java.util.stream.Collectors.groupingBy(
                            v -> v.getDestino().getNombre(),
                            java.util.stream.Collectors.toList()))
                    .forEach((destino, vuelosDestino) -> {
                        try {
                            int totalCapacidad = vuelosDestino.stream()
                                    .mapToInt(Vuelo::getCapacidad)
                                    .sum();
                            int totalPasajeros = vuelosDestino.stream()
                                    .mapToInt(v -> v.getPasajeros().size())
                                    .sum();
                            double ocupacion = totalCapacidad > 0 ? (totalPasajeros * 100.0 / totalCapacidad) : 0;
                            
                            writer.append(escaparCSV(destino)).append(",");
                            writer.append(String.valueOf(vuelosDestino.size())).append(",");
                            writer.append(String.valueOf(totalPasajeros)).append(",");
                            writer.append(String.valueOf(totalCapacidad)).append(",");
                            writer.append(String.format("%.2f", ocupacion)).append("\n");
                        } catch (IOException e) {
                            logger.error("Error escribiendo reporte", e);
                        }
                    });
            
            writer.flush();
            logger.info("Reporte de destinos exportado: {}", filename);
            return filename;
        } catch (IOException e) {
            logger.error("Error exportando reporte de destinos", e);
            return null;
        }
    }

    
    private static String escaparCSV(String valor) {
        if (valor == null) {
            return "";
        }
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}
