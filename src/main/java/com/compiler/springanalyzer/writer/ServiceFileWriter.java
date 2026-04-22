package com.compiler.springanalyzer.writer;

import com.compiler.springanalyzer.model.MethodAnalysis;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Writes one JSON file per service, containing an array of method objects.
 */
public final class ServiceFileWriter {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);

    private ServiceFileWriter() {}

    public static void writePerService(Path outDir, List<MethodAnalysis> methods) throws IOException {
        Files.createDirectories(outDir);

        Map<String, List<MethodAnalysis>> grouped = methods.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        m -> m.service() == null ? "UnknownService" : m.service(),
                        LinkedHashMap::new,
                        java.util.stream.Collectors.toList()
                ));

        for (Map.Entry<String, List<MethodAnalysis>> e : grouped.entrySet()) {
            String service = sanitizeFileName(e.getKey());
            Path file = outDir.resolve(service + ".json");
            MAPPER.writeValue(file.toFile(), e.getValue());
        }
    }

    private static String sanitizeFileName(String s) {
        String cleaned = s.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (cleaned.isBlank()) {
            return "service";
        }
        return cleaned;
    }
}

