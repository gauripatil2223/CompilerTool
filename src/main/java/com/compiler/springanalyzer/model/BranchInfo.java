package com.compiler.springanalyzer.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record BranchInfo(
        @JsonProperty("condition") String condition,
        @JsonProperty("calls") List<String> calls
) {}
