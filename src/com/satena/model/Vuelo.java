package com.satena.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class Vuelo {
    private int id;
    private String numeroVuelo;
    private Destino destino;
    private LocalDateTime fechaHora;
    private int capacidad;
    private List<Pasajero> pasajeros;

    public Vuelo(int id, String numeroVuelo, Destino destino, LocalDateTime fechaHora, int capacidad) {
        this.id = id;
        this.numeroVuelo = numeroVuelo;
        this.destino = destino;
        this.fechaHora = fechaHora;
        this.capacidad = capacidad;
        this.pasajeros = new ArrayList<>();
    }

    public Vuelo(String numeroVuelo, Destino destino, LocalDateTime fechaHora, int capacidad) {
        this.numeroVuelo = numeroVuelo;
        this.destino = destino;
        this.fechaHora = fechaHora;
        this.capacidad = capacidad;
        this.pasajeros = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNumeroVuelo() {
        return numeroVuelo;
    }

    public Destino getDestino() {
        return destino;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public List<Pasajero> getPasajeros() {
        return new ArrayList<>(pasajeros);
    }

    public void setPasajeros(List<Pasajero> pasajeros) {
        this.pasajeros = new ArrayList<>();
        if (pasajeros != null) {
            this.pasajeros.addAll(pasajeros);
        }
    }

    public boolean agregarPasajero(Pasajero pasajero) {
        if (pasajeros.size() < capacidad) {
            pasajeros.add(pasajero);
            return true;
        }
        return false;
    }

    public int getLugaresDisponibles() {
        return capacidad - pasajeros.size();
    }

    public boolean estaLleno() {
        return pasajeros.size() >= capacidad;
    }

    @Override
    public String toString() {
        return numeroVuelo + " - " + destino.getNombre() + 
               " (" + getLugaresDisponibles() + " lugares disponibles)";
    }
}
