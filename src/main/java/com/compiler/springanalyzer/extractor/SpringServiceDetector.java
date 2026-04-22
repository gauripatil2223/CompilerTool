package com.compiler.springanalyzer.extractor;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.expr.AnnotationExpr;

/**
 * Detects Spring's {@code @Service} without loading Spring at runtime (import / FQN heuristics).
 */
public final class SpringServiceDetector {

    public static final String SPRING_SERVICE_FQN = "org.springframework.stereotype.Service";

    private SpringServiceDetector() {}

    public static boolean isServiceClass(ClassOrInterfaceDeclaration type, CompilationUnit cu) {
        if (!type.isClassOrInterfaceDeclaration() || type.isInterface()) {
            return false;
        }
        for (AnnotationExpr ann : type.getAnnotations()) {
            if (SPRING_SERVICE_FQN.equals(ann.getNameAsString())) {
                return true;
            }
            if ("Service".equals(ann.getNameAsString()) && importsSpringService(cu)) {
                return true;
            }
        }
        return false;
    }

    private static boolean importsSpringService(CompilationUnit cu) {
        return cu.getImports().stream().anyMatch(i -> {
            String name = i.getNameAsString();
            if (i.isAsterisk()) {
                return SPRING_SERVICE_FQN.equals(name + ".Service")
                        || "org.springframework.stereotype".equals(name);
            }
            return SPRING_SERVICE_FQN.equals(name);
        });
    }
}
