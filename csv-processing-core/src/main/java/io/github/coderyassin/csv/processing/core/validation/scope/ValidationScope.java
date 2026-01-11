package io.github.coderyassin.csv.processing.core.validation.scope;

public enum ValidationScope {

    FILE("structure, headers"),
    LINE("fail fast line"),
    FIELD("null, type"),
    GLOBAL("limits, performance");

    String scope;

    ValidationScope(String scope) {
       this.scope = scope;
    }
}
