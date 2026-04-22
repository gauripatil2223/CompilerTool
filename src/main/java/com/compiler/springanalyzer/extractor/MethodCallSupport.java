package com.compiler.springanalyzer.extractor;

import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.visitor.VoidVisitorAdapter;
import com.github.javaparser.resolution.UnsolvedSymbolException;
import com.github.javaparser.resolution.declarations.ResolvedMethodDeclaration;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

final class MethodCallSupport {

    private MethodCallSupport() {}

    static List<String> collectCallsInSubtree(Node root, Function<MethodCallExpr, String> formatter) {
        Set<String> ordered = new LinkedHashSet<>();
        root.accept(new VoidVisitorAdapter<Void>() {
            @Override
            public void visit(MethodCallExpr n, Void arg) {
                super.visit(n, arg);
                ordered.add(formatter.apply(n));
            }
        }, null);
        return new ArrayList<>(ordered);
    }

    static String resolveCall(MethodCallExpr call) {
        try {
            ResolvedMethodDeclaration resolved = call.resolve();
            String type = resolved.declaringType().getQualifiedName();
            return type + "#" + resolved.getName();
        } catch (UnsolvedSymbolException | UnsupportedOperationException | IllegalStateException e) {
            return call.getNameAsString();
        }
    }

    static String simpleCallName(MethodCallExpr call) {
        return call.getNameAsString();
    }
}
