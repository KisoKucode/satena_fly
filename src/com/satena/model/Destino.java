package com.satena.model;


public class Destino {
    private int id;
    private String nombre;
    private String pais;
    private String ciudad;

    public Destino(int id, String nombre, String pais, String ciudad) {
        this.id = id;
        this.nombre = nombre;
        this.pais = pais;
        this.ciudad = ciudad;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getPais() {
        return pais;
    }

    public String getCiudad() {
        return ciudad;
    }

    @Override
    public String toString() {
        return nombre + " - " + ciudad + ", " + pais;
    }
}
