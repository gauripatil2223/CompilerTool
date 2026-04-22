package com.compiler.springanalyzer.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record MethodAnalysis(
        @JsonProperty("service") String service,
        @JsonProperty("methodName") String methodName,
        @JsonProperty("inputs") List<ParameterInfo> inputs,
        @JsonProperty("output") String output,
        @JsonProperty("dependencies") List<String> dependencies,
        @JsonProperty("branches") List<BranchInfo> branches
) {}
