package edu.cerp.checkin.persistencia;

import edu.cerp.checkin.model.Inscripcion;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Guarda y carga inscripciones en CSV: nombre;documento;curso;fechaISO */
public class ArchivoManager {

    private final Path dataDir;
    private final Path csvPath;
    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public ArchivoManager() {
        this("data", "inscripciones.csv");
    }

    public ArchivoManager(String carpeta, String archivo) {
        this.dataDir = Paths.get(carpeta);
        this.csvPath = dataDir.resolve(archivo);
        ensureReady();
    }

    private void ensureReady() {
        try {
            if (!Files.exists(dataDir)) Files.createDirectories(dataDir);
            if (!Files.exists(csvPath)) Files.createFile(csvPath);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo preparar " + csvPath, e);
        }
    }

    /**
     * Agrega una línea al final (append).
     */
    public void append(Inscripcion i) {
        String linea = toCsv(i) + System.lineSeparator();
        try {
            Files.writeString(csvPath, linea, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo escribir en " + csvPath, e);
        }
    }

    /**
     * Lee todas las inscripciones.
     */
    public List<Inscripcion> loadAll() {
        List<Inscripcion> out = new ArrayList<>();
        try {
            if (!Files.exists(csvPath)) return out;
            List<String> lineas = Files.readAllLines(csvPath, StandardCharsets.UTF_8);
            for (String l : lineas) {
                if (l == null || l.isBlank()) continue;
                Inscripcion i = fromCsv(l);
                if (i != null) out.add(i);
            }
        } catch (IOException e) {
            throw new RuntimeException("No se pudo leer " + csvPath, e);
        }
        return out;
    }

    // ---------- helpers ----------
    private String toCsv(Inscripcion i) {
        return i.getNombre() + ";" +
                i.getDocumento() + ";" +
                i.getCurso() + ";" +
                (i.getFechaHora() != null ? i.getFechaHora().format(ISO) : LocalDateTime.now().format(ISO));
    }

    private Inscripcion fromCsv(String linea) {
        String[] p = linea.split(";");
        if (p.length < 4) return null;

        String nombre = p[0];
        String documento = p[1];
        String curso = p[2];

        LocalDateTime fecha;
        try {
            fecha = LocalDateTime.parse(p[3], ISO);
        } catch (Exception e) {
            fecha = LocalDateTime.now();
        }

        // Tu Inscripcion exige 4 parámetros
        return new Inscripcion(nombre, documento, curso, fecha);
    }
}

