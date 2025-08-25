package com.olimpiadas.servicios;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;
import com.olimpiadas.modelos.Atleta;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class GestorJson implements PersistenciaDatos {
    private static final String NOMBRE_ARCHIVO = "atletas.json";
    private Gson gson;

    public GestorJson() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (date, type, context) -> {
                    return new com.google.gson.JsonPrimitive(date.format(DateTimeFormatter.ISO_LOCAL_DATE));
                })
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, type, context) -> {
                    return LocalDate.parse(json.getAsJsonPrimitive().getAsString(), DateTimeFormatter.ISO_LOCAL_DATE);
                })
                .create();
    }

    @Override
    public void guardarDatos(List<Atleta> atletas) {
        try (FileWriter writer = new FileWriter(NOMBRE_ARCHIVO)) {
            gson.toJson(atletas, writer);
            System.out.println("Datos guardados con éxito en " + NOMBRE_ARCHIVO);
        } catch (IOException e) {
            System.err.println("Error al guardar los datos: " + e.getMessage());
        }
    }

    @Override
    public List<Atleta> cargarDatos() {
        try (FileReader reader = new FileReader(NOMBRE_ARCHIVO)) {
            StringBuilder fileContent = new StringBuilder();
            int character;
            while ((character = reader.read()) != -1) {
                fileContent.append((char) character);
            }

            if (fileContent.toString().trim().isEmpty()) {
                System.out.println("El archivo de datos está vacío. Se creará un nuevo archivo al guardar.");
                return new ArrayList<>();
            }

            Type tipoListaAtletas = new TypeToken<ArrayList<Atleta>>() {}.getType();
            List<Atleta> atletasCargados = gson.fromJson(fileContent.toString(), tipoListaAtletas);
            return atletasCargados != null ? atletasCargados : new ArrayList<>();
        } catch (IOException e) {
            System.err.println("Error al cargar los datos: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}