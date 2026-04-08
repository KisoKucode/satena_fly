package com.satena.model;


public class Pasajero extends Persona {
    private int id;
    private String asiento;
    private int idVuelo;

    public Pasajero(int id, String nombre, String apellido, String identificacion, 
                    String numeroTelefonico, String asiento, int idVuelo) {
        super(nombre, apellido, identificacion, numeroTelefonico);
        this.id = id;
        this.asiento = asiento;
        this.idVuelo = idVuelo;
    }

    public Pasajero(String nombre, String apellido, String identificacion, 
                    String numeroTelefonico, String asiento, int idVuelo) {
        super(nombre, apellido, identificacion, numeroTelefonico);
        this.asiento = asiento;
        this.idVuelo = idVuelo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAsiento() {
        return asiento;
    }

    public void setAsiento(String asiento) {
        this.asiento = asiento;
    }

    public int getIdVuelo() {
        return idVuelo;
    }

    public void setIdVuelo(int idVuelo) {
        this.idVuelo = idVuelo;
    }

    
    @Override
    public String obtenerInformacion() {
        return "Pasajero: " + nombre + " " + apellido + 
               "\nIdentificación: " + identificacion +
               "\nTeléfono: " + numeroTelefonico +
               "\nAsiento: " + asiento;
    }
}
