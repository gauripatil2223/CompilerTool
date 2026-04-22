package com.compiler.springanalyzer.parser;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.github.javaparser.symbolsolver.JavaSymbolSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.JavaParserTypeSolver;
import com.github.javaparser.symbolsolver.resolution.typesolvers.ReflectionTypeSolver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Configures JavaParser with a {@link CombinedTypeSolver} over discovered {@code src/main/java} roots
 * plus the JDK reflection solver.
 */
public final class ProjectParser {

    private ProjectParser() {}

    public static JavaParser createParser(Path projectRoot, Collection<Path> javaFiles) {
        CombinedTypeSolver combined = new CombinedTypeSolver();
        combined.add(new ReflectionTypeSolver(false));

        for (Path root : inferSourceRoots(projectRoot, javaFiles)) {
            combined.add(new JavaParserTypeSolver(root.toFile()));
        }

        ParserConfiguration config = new ParserConfiguration()
                .setSymbolResolver(new JavaSymbolSolver(combined));
        return new JavaParser(config);
    }

    /**
     * Infer {@code src/main/java} directories from file paths; fall back to project root.
     */
    static Set<Path> inferSourceRoots(Path projectRoot, Collection<Path> javaFiles) {
        Set<Path> roots = new LinkedHashSet<>();
        String marker = "/src/main/java";
        for (Path f : javaFiles) {
            String s = f.toAbsolutePath().normalize().toString().replace('\\', '/');
            int i = s.indexOf(marker);
            if (i >= 0) {
                roots.add(Path.of(s.substring(0, i + marker.length())));
            }
        }
        if (roots.isEmpty()) {
            Path fallback = projectRoot.resolve("src/main/java");
            roots.add(Files.isDirectory(fallback) ? fallback : projectRoot);
        }
        return roots;
    }
}
