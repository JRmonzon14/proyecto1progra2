package com.olimpiadas.servicios;

import com.olimpiadas.modelos.Atleta;

import java.util.List;

public interface PersistenciaDatos {
    void guardarDatos(List<Atleta> atletas);
    List<Atleta> cargarDatos();
}