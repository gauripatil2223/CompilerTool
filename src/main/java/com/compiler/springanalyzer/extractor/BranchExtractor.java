package com.compiler.springanalyzer.extractor;

import com.compiler.springanalyzer.model.BranchInfo;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.Statement;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Collects {@code if}/{@code else} branches with textual conditions and method calls per branch.
 * Visits every {@link IfStmt} in a method body except {@code else if} heads already chained from an outer {@link IfStmt}.
 */
public final class BranchExtractor {

    private BranchExtractor() {}

    public static List<BranchInfo> extractBranches(
            BlockStmt body,
            Function<MethodCallExpr, String> callFormatter
    ) {
        List<BranchInfo> branches = new ArrayList<>();
        if (body == null) {
            return branches;
        }
        for (IfStmt ifStmt : body.findAll(IfStmt.class)) {
            if (isDirectElseIf(ifStmt)) {
                continue;
            }
            visitIf(ifStmt, branches, callFormatter);
        }
        return branches;
    }

    private static boolean isDirectElseIf(IfStmt ifStmt) {
        return ifStmt.getParentNode()
                .filter(IfStmt.class::isInstance)
                .map(IfStmt.class::cast)
                .flatMap(IfStmt::getElseStmt)
                .map(elseSt -> elseSt == ifStmt)
                .orElse(false);
    }

    private static void visitIf(
            IfStmt ifStmt,
            List<BranchInfo> out,
            Function<MethodCallExpr, String> callFormatter
    ) {
        String condition = ifStmt.getCondition().toString();
        List<String> thenCalls = MethodCallSupport.collectCallsInSubtree(ifStmt.getThenStmt(), callFormatter);
        out.add(new BranchInfo(condition, thenCalls));

        if (ifStmt.getElseStmt().isEmpty()) {
            return;
        }
        Statement elseStmt = ifStmt.getElseStmt().get();
        if (elseStmt instanceof IfStmt childIf) {
            visitIf(childIf, out, callFormatter);
        } else {
            List<String> elseCalls = MethodCallSupport.collectCallsInSubtree(elseStmt, callFormatter);
            out.add(new BranchInfo("else", elseCalls));
        }
    }
}
