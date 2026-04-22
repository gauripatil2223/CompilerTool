package com.compiler.springanalyzer.writer;

import com.compiler.springanalyzer.model.MethodAnalysis;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Writes analyzed methods as JSON. Default: a JSON array; {@code --ndjson}: one object per line.
 */
public final class JsonOutputWriter implements AutoCloseable {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT)
            .disable(JsonGenerator.Feature.AUTO_CLOSE_TARGET);

    private final Writer writer;
    private final boolean ndjson;
    private boolean arrayOpened;

    public JsonOutputWriter(OutputStream out, boolean ndjson) {
        this.writer = new BufferedWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8));
        this.ndjson = ndjson;
    }

    public static JsonOutputWriter openFile(Path file, boolean ndjson) throws IOException {
        return new JsonOutputWriter(Files.newOutputStream(file), ndjson);
    }

    public void write(MethodAnalysis analysis) throws IOException {
        if (ndjson) {
            MAPPER.writeValue(writer, analysis);
            writer.write('\n');
        } else {
            if (!arrayOpened) {
                writer.write("[\n");
                arrayOpened = true;
            } else {
                writer.write(",\n");
            }
            MAPPER.writeValue(writer, analysis);
        }
        writer.flush();
    }

    @Override
    public void close() throws IOException {
        if (!ndjson) {
            if (!arrayOpened) {
                writer.write("[]\n");
            } else {
                writer.write("\n]\n");
            }
        }
        writer.flush();
        writer.close();
    }
}
