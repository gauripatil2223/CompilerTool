package com.compiler.springanalyzer;

import com.compiler.springanalyzer.extractor.ServiceMethodExtractor;
import com.compiler.springanalyzer.model.MethodAnalysis;
import com.compiler.springanalyzer.parser.ProjectParser;
import com.compiler.springanalyzer.scanner.JavaFileScanner;
import com.compiler.springanalyzer.writer.JsonOutputWriter;
import com.compiler.springanalyzer.writer.ServiceFileWriter;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * CLI entry: {@code java -jar ... <projectRoot> [--out path] [--ndjson]}
 */
public final class SpringAnalyzerCli {

    private SpringAnalyzerCli() {}

    public static void main(String[] args) throws Exception {
        Args a = Args.parse(args);
        Path root = Path.of(a.projectRoot).toAbsolutePath().normalize();

        List<Path> files = JavaFileScanner.scan(root);
        JavaParser parser = ProjectParser.createParser(root, files);

        List<MethodAnalysis> all = new ArrayList<>();
        for (Path file : files) {
            ParseResult<CompilationUnit> pr = parser.parse(file);
            if (!pr.getProblems().isEmpty()) {
                System.err.println("Parse errors in " + file + ":");
                pr.getProblems().forEach(p -> System.err.println("  " + p));
            }
            if (pr.getResult().isEmpty()) {
                continue;
            }
            CompilationUnit cu = pr.getResult().get();
            all.addAll(ServiceMethodExtractor.extractFromCompilationUnit(cu));
        }

        if (a.outputDir != null) {
            ServiceFileWriter.writePerService(Path.of(a.outputDir), all);
        } else if (a.outputFile != null) {
            try (JsonOutputWriter out = JsonOutputWriter.openFile(Path.of(a.outputFile), a.ndjson)) {
                for (MethodAnalysis m : all) {
                    out.write(m);
                }
            }
        } else {
            try (JsonOutputWriter out = new JsonOutputWriter(System.out, a.ndjson)) {
                for (MethodAnalysis m : all) {
                    out.write(m);
                }
            }
        }
    }

    private static final class Args {
        final String projectRoot;
        final String outputFile;
        final String outputDir;
        final boolean ndjson;

        Args(String projectRoot, String outputFile, String outputDir, boolean ndjson) {
            this.projectRoot = projectRoot;
            this.outputFile = outputFile;
            this.outputDir = outputDir;
            this.ndjson = ndjson;
        }

        static Args parse(String[] args) {
            if (args.length == 0) {
                usageAndExit();
            }
            String root = null;
            String out = null;
            String outDir = null;
            boolean ndjson = false;
            for (int i = 0; i < args.length; i++) {
                String s = args[i];
                if ("--out".equals(s) || "-o".equals(s)) {
                    if (i + 1 >= args.length) {
                        usageAndExit();
                    }
                    out = args[++i];
                } else if ("--outDir".equals(s)) {
                    if (i + 1 >= args.length) {
                        usageAndExit();
                    }
                    outDir = args[++i];
                } else if ("--ndjson".equals(s)) {
                    ndjson = true;
                } else if (s.startsWith("-")) {
                    usageAndExit();
                } else if (root == null) {
                    root = s;
                } else {
                    usageAndExit();
                }
            }
            if (root == null) {
                usageAndExit();
            }
            return new Args(root, out, outDir, ndjson);
        }

        static void usageAndExit() {
            System.err.println("Usage: spring-analyzer <projectRoot> [--out|-o file] [--outDir dir] [--ndjson]");
            System.exit(2);
        }
    }
}
