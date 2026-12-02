package io.mvnpm.importmap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

import io.mvnpm.importmap.model.Scopes;

/**
 * Test for the {@link Scopes} class.
 *
 * @author Luca Pfaffinger (luca.pfaffinger@gmail.com)
 */
class ScopesTest {

    @Test
    void testIdenticalKeysInDifferentScopes() {

        Scopes scopes = new Scopes();
        scopes.addMapping("/package-a/", "utils", "/x.js");
        scopes.addMapping("/package-b/", "utils", "/y.js");

        assertEquals(2, scopes.getScopes().size());
        assertEquals("/x.js", scopes.getScopes().get("/package-a/").get("utils"));
        assertEquals("/y.js", scopes.getScopes().get("/package-b/").get("utils"));
    }

    @Test
    void testMergeWithinSameScope() {
        Scopes first = new Scopes();
        first.addMapping("/package-a/", "utils", "/x.js");

        Scopes second = new Scopes();
        second.addMapping("/package-a/", "helpers", "/y.js");

        first.merge(second);
        assertEquals(Map.of("utils", "/x.js", "helpers", "/y.js"), first.getScopes().get("/package-a/"));
    }

    @Test
    void testMergeReturnsSameInstance() {
        Scopes scopes = new Scopes();
        Scopes other = new Scopes();
        other.addMapping("/package-a/", "utils", "/x.js");

        assertSame(scopes, scopes.merge(other));
    }

    @Test
    void testFluentMethodsReturnSameInstance() {
        Scopes scopes = new Scopes();

        assertSame(scopes, scopes.addMapping("/package-a/", "utils", "/x.js"));
        assertSame(scopes, scopes.addMappings("/package-a/", Map.of("helpers", "/y.js")));
    }

    @Test
    void testMergeDoesNotShareInnerMaps() {
        Scopes source = new Scopes();
        source.addMapping("/package-a/", "utils", "/x.js");

        Scopes destination = new Scopes().merge(source);
        destination.addMapping("/package-a/", "helpers", "/y.js");

        assertFalse(source.getScopes().get("/package-a/").containsKey("helpers"));
    }

    @Test
    void testConstructorCopiesInnerMaps() {
        Scopes original = new Scopes();
        original.addMapping("/package-a/", "utils", "/x.js");

        Scopes copy = new Scopes(original.getScopes());
        copy.addMapping("/package-a/", "helpers", "/y.js");

        assertFalse(original.getScopes().get("/package-a/").containsKey("helpers"));
    }

    @Test
    void testMergeOverwritesExistingMapping() {
        Scopes first = new Scopes();
        first.addMapping("/package-a/", "utils", "/x.js");

        Scopes second = new Scopes();
        second.addMapping("/package-a/", "utils", "/y.js");

        first.merge(second);

        assertEquals("/y.js", first.getScopes().get("/package-a/").get("utils"));
    }

    @Test
    void testClear() {
        Scopes scopes = new Scopes();
        scopes.addMapping("/package-a/", "utils", "/x.js");

        assertFalse(scopes.isEmpty());

        scopes.clear();
        assertTrue(scopes.isEmpty());
    }
}
