package com.compiler.springanalyzer.extractor;

import com.compiler.springanalyzer.model.BranchInfo;
import com.compiler.springanalyzer.model.MethodAnalysis;
import com.compiler.springanalyzer.model.ParameterInfo;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.stmt.BlockStmt;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Extracts per-method JSON model for {@link SpringServiceDetector Spring @Service} types.
 */
public final class ServiceMethodExtractor {

    private ServiceMethodExtractor() {}

    public static List<MethodAnalysis> extractFromCompilationUnit(CompilationUnit cu) {
        List<MethodAnalysis> results = new ArrayList<>();
        Function<MethodCallExpr, String> formatter = MethodCallSupport::resolveCall;

        cu.findAll(ClassOrInterfaceDeclaration.class).stream()
                .filter(c -> !c.isInterface())
                .filter(c -> SpringServiceDetector.isServiceClass(c, cu))
                .forEach(cls -> extractForClass(cls, formatter, results));
        return results;
    }

    private static void extractForClass(
            ClassOrInterfaceDeclaration cls,
            Function<MethodCallExpr, String> callFormatter,
            List<MethodAnalysis> sink
    ) {
        String serviceName = cls.getNameAsString();
        for (MethodDeclaration method : cls.getMethods()) {
            if (method.isAbstract() || method.isNative()) {
                continue;
            }
            BlockStmt body = method.getBody().orElse(null);
            List<ParameterInfo> inputs = method.getParameters().stream()
                    .map(ServiceMethodExtractor::toParameterInfo)
                    .toList();

            List<String> dependencies = body == null
                    ? List.of()
                    : MethodCallSupport.collectCallsInSubtree(body, callFormatter);

            List<BranchInfo> branches = BranchExtractor.extractBranches(body, callFormatter);

            sink.add(new MethodAnalysis(
                    serviceName,
                    method.getNameAsString(),
                    inputs,
                    method.getType().asString(),
                    dependencies,
                    branches
            ));
        }
    }

    private static ParameterInfo toParameterInfo(Parameter p) {
        return new ParameterInfo(p.getType().asString(), p.getNameAsString());
    }
}
