package com.olimpiadas.servicios;

public class FabricaGestores {

    public static PersistenciaDatos crearGestorJson() {
        return new GestorJson();
    }
}