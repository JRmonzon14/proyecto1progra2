package com.olimpiadas.servicios;

import com.olimpiadas.modelos.Atleta;
import com.olimpiadas.modelos.SesionEntrenamiento;
import java.util.List;

public interface Estadistica {
    double calcularPromedio(List<SesionEntrenamiento> sesiones);
    double obtenerMejorMarca(List<SesionEntrenamiento> sesiones);
    void mostrarEvolucion(List<SesionEntrenamiento> sesiones);
    void compararAtletas(List<Atleta> atletas);
    void resumenMensual(Atleta atleta);
    void mejorMarcaPorDisciplina(List<Atleta> atletas);
}