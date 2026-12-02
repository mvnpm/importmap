package io.mvnpm.importmap.model;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

public class Imports {

    private Map<String, String> imports = new HashMap<>();

    private Scopes scopes = new Scopes();

    public Imports() {

    }

    public Imports(Map<String, String> imports) {
        setImports(imports);
    }

    public Imports(Map<String, String> imports, Scopes scopes) {
        setImports(imports);
        setScopes(scopes);
    }

    public Map<String, String> getImports() {
        return imports;
    }

    public void setImports(Map<String, String> imports) {
        this.imports = imports == null ? new HashMap<>() : imports;
    }

    @JsonInclude(value = JsonInclude.Include.CUSTOM, valueFilter = EmptyScopesFilter.class)
    public Scopes getScopes() {
        return scopes;
    }

    public void setScopes(Scopes scopes) {
        this.scopes = scopes == null ? new Scopes() : scopes;
    }

    public static final class EmptyScopesFilter {

        @Override
        public boolean equals(Object value) {
            return value == null || (value instanceof Scopes s && s.isEmpty());
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }
}
