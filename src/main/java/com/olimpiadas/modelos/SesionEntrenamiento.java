package com.olimpiadas.modelos;

import java.time.LocalDate;

public class SesionEntrenamiento {
    private LocalDate fecha;
    private double rendimiento;

    public SesionEntrenamiento(LocalDate fecha, double rendimiento) {
        this.fecha = fecha;
        this.rendimiento = rendimiento;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public double getRendimiento() {
        return rendimiento;
    }
}