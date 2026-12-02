package io.mvnpm.importmap.model;

import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * A dedicated object for storing the needed data-structure of the
 * {@code scopes} objects of {@code importmap}s.
 *
 * @author Luca Pfaffinger (luca.pfaffinger@gmail.com)
 */
public class Scopes {

    private final Map<String, Map<String, String>> scopes = new HashMap<>();

    public Scopes() {

    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public Scopes(Map<String, Map<String, String>> scopes) {
        if (scopes != null) {
            scopes.forEach(this::addMappings);
        }
    }

    @JsonValue
    public Map<String, Map<String, String>> getScopes() {
        return scopes;
    }

    public Scopes addMapping(String scope, String key, String value) {
        scopes.computeIfAbsent(scope, k -> new HashMap<>()).put(key, value);
        return this;
    }

    public Scopes addMappings(String scope, Map<String, String> mappings) {
        scopes.computeIfAbsent(scope, k -> new HashMap<>()).putAll(mappings);
        return this;
    }

    public Map<String, String> getMappings(String scope) {
        return scopes.getOrDefault(scope, Map.of());
    }

    public String getMapping(String scope, String key) {
        return getMappings(scope).get(key);
    }

    public Scopes merge(Scopes other) {
        other.scopes.forEach(this::addMappings);
        return this;
    }

    public int size() {
        return scopes.size();
    }

    public boolean isEmpty() {
        return scopes.isEmpty();
    }

    public void clear() {
        scopes.clear();
    }
}
