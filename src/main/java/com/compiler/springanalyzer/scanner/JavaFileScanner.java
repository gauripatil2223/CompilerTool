package com.compiler.springanalyzer.scanner;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * Collects {@code .java} sources under a project root, excluding conventional test trees and names.
 */
public final class JavaFileScanner {

    private JavaFileScanner() {}

    public static List<Path> scan(Path projectRoot) throws IOException {
        if (!Files.isDirectory(projectRoot)) {
            throw new IllegalArgumentException("Not a directory: " + projectRoot);
        }
        List<Path> out = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(projectRoot)) {
            walk.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".java"))
                    .filter(JavaFileScanner::isNotTestPath)
                    .forEach(out::add);
        }
        return out;
    }

    private static boolean isNotTestPath(Path file) {
        Path normalized = file.toAbsolutePath().normalize();
        String full = normalized.toString().replace('\\', '/');
        if (full.contains("/src/test/")) {
            return false;
        }
        String simple = normalized.getFileName().toString();
        if (simple.endsWith("Test.java") || simple.endsWith("Tests.java")) {
            return false;
        }
        return true;
    }
}
