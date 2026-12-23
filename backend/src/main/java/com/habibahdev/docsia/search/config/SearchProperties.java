package com.habibahdev.docsia.search.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("search")
public record SearchProperties(double minSimilarity, int topK) {}
