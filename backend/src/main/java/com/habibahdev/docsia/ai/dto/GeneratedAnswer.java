package com.habibahdev.docsia.ai.dto;

public record GeneratedAnswer(
    boolean answerable, String definition, String exampleCode, boolean exampleGenerated) {}
