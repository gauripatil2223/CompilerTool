package com.compiler.springanalyzer.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ParameterInfo(
        @JsonProperty("type") String type,
        @JsonProperty("name") String name
) {}
