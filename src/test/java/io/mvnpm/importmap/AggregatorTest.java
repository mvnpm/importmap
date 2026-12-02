package io.mvnpm.importmap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import io.mvnpm.importmap.model.Imports;
import io.mvnpm.importmap.model.Scopes;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

public class AggregatorTest {

    public AggregatorTest() {
    }

    @BeforeAll
    public static void setUpClass() {
    }

    @AfterAll
    public static void tearDownClass() {
    }

    @BeforeEach
    public void setUp() {
    }

    @AfterEach
    public void tearDown() {
    }

    @Test
    public void testAggregateAsJson() throws JacksonException {
        Aggregator aggregator = new Aggregator();
        String importmap = aggregator.aggregateAsJson();

        System.out.println(importmap);

        ObjectMapper mapper = new ObjectMapper();
        Map<String, Map<String, String>> actualMap = mapper.readValue(importmap, new TypeReference<>() {
        });

        assertEquals("/_static/at/lit-labs/labs/ssr-dom-shim/1.6.0/",
                actualMap.get("imports").get("@lit-labs/ssr-dom-shim/"));
        assertEquals("/_static/trusted-types/2.0.7/index.js", actualMap.get("imports").get("@types/trusted-types"));
        assertEquals("/_static/lit-element/4.0.6/index.js", actualMap.get("imports").get("lit-element"));
        assertEquals("/_static/reactive-element/2.1.2/reactive-element.js",
                actualMap.get("imports").get("@lit/reactive-element"));
        assertEquals("/_static/lit/3.1.4/index.js", actualMap.get("imports").get("lit"));
        assertEquals("/_static/lit-element/4.0.6/", actualMap.get("imports").get("lit-element/"));
        assertEquals("/_static/lit-html/3.1.4/", actualMap.get("imports").get("lit-html/"));
        assertEquals("/_static/trusted-types/2.0.7/", actualMap.get("imports").get("@types/trusted-types/"));
        assertEquals("/_static/lit/3.1.4/", actualMap.get("imports").get("lit/"));
        assertEquals("/_static/reactive-element/2.1.2/", actualMap.get("imports").get("@lit/reactive-element/"));
        assertEquals("/_static/lit-html/3.1.4/lit-html.js", actualMap.get("imports").get("lit-html"));
        assertEquals("/_static/at/lit-labs/labs/ssr-dom-shim/1.6.0/index.js",
                actualMap.get("imports").get("@lit-labs/ssr-dom-shim"));
    }

    @Test
    public void testAggregateAsJs() throws JacksonException {
        Aggregator aggregator = new Aggregator();
        String importjs = aggregator.aggregateAsJs();

        System.out.println(importjs);

        assertTrue(importjs.contains("/_static/at/lit-labs/labs/ssr-dom-shim/1.6.0/"));
        assertTrue(importjs.contains("/_static/trusted-types/2.0.7/index.js"));
        assertTrue(importjs.contains("/_static/lit-element/4.0.6/index.js"));
        assertTrue(importjs.contains("/_static/reactive-element/2.1.2/reactive-element.js"));
        assertTrue(importjs.contains("/_static/lit/3.1.4/index.js"));
        assertTrue(importjs.contains("/_static/lit-element/4.0.6/"));
        assertTrue(importjs.contains("/_static/lit-html/3.1.4/"));
        assertTrue(importjs.contains("/_static/trusted-types/2.0.7/"));
        assertTrue(importjs.contains("/_static/lit/3.1.4/"));
        assertTrue(importjs.contains("/_static/reactive-element/2.1.2/"));
        assertTrue(importjs.contains("/_static/lit-html/3.1.4/lit-html.js"));
        assertTrue(importjs.contains("/_static/at/lit-labs/labs/ssr-dom-shim/1.6.0/index.js"));
    }

    @Test
    public void testAggregateAsJsWithRoot() throws JacksonException {
        Aggregator aggregator = new Aggregator();
        String importjs = aggregator.aggregateAsJs("/node_modules");

        System.out.println(importjs);

        assertTrue(importjs.contains("/node_modules/_static/at/lit-labs/labs/ssr-dom-shim/1.6.0/"));
        assertTrue(importjs.contains("/node_modules/_static/trusted-types/2.0.7/index.js"));
        assertTrue(importjs.contains("/node_modules/_static/lit-element/4.0.6/index.js"));
        assertTrue(importjs.contains("/node_modules/_static/reactive-element/2.1.2/reactive-element.js"));
        assertTrue(importjs.contains("/node_modules/_static/lit/3.1.4/index.js"));
        assertTrue(importjs.contains("/node_modules/_static/lit-element/4.0.6/"));
        assertTrue(importjs.contains("/node_modules/_static/lit-html/3.1.4/"));
        assertTrue(importjs.contains("/node_modules/_static/trusted-types/2.0.7/"));
        assertTrue(importjs.contains("/node_modules/_static/lit/3.1.4/"));
        assertTrue(importjs.contains("/node_modules/_static/reactive-element/2.1.2/"));
        assertTrue(importjs.contains("/node_modules/_static/lit-html/3.1.4/lit-html.js"));
        assertTrue(importjs.contains("/node_modules/_static/at/lit-labs/labs/ssr-dom-shim/1.6.0/index.js"));
    }

    @Test
    public void testAggregateScopedMappings() {
        Aggregator aggregator = new Aggregator();
        aggregator.addScopedMapping("/_static/package-a/1.0.0/", "utils", "/_static/library-x/1.0.0/index.js");
        aggregator.addScopedMapping("/_static/package-b/1.0.0/", "utils", "/_static/library-y/2.0.0/index.js");

        Imports result = aggregator.aggregate(false);
        Scopes scopes = result.getScopes();

        assertEquals(2, scopes.getScopes().size());
        assertEquals("/_static/library-x/1.0.0/index.js",
                scopes.getMapping("/_static/package-a/1.0.0/", "utils"));
        assertEquals("/_static/library-y/2.0.0/index.js",
                scopes.getMapping("/_static/package-b/1.0.0/", "utils"));
        assertFalse(result.getImports().containsKey("utils"));
    }

    @Test
    public void testAggregateScopesAsJson() {
        Aggregator aggregator = new Aggregator();
        aggregator.addScopedMapping("/package-a/", "utils", "/x.js");

        String json = aggregator.aggregateAsJson(false);
        Imports restored = ImportsDataBinding.toImports(json);
        assertEquals("/x.js", restored.getScopes().getMapping("/package-a/", "utils"));
    }

    @Test
    public void testLegacyImportMap() {
        String json = """
                {
                  "imports": {
                    "lit": "/lit/index.js"
                  }
                }
                """;

        Imports imports = ImportsDataBinding.toImports(json);
        assertEquals("/lit/index.js", imports.getImports().get("lit"));
        assertTrue(imports.getScopes().isEmpty());
        assertFalse(ImportsDataBinding.toJson(imports).contains("\"scopes\""));
    }

    @Test
    public void testScopeOnlyImportMap() {
        String json = """
                {
                  "scopes": {
                    "/package-a/": {
                      "utils": "/x.js"
                    }
                  }
                }
                """;

        Imports imports = ImportsDataBinding.toImports(json);
        assertTrue(imports.getImports().isEmpty());
        assertEquals("/x.js", imports.getScopes().getMapping("/package-a/", "utils"));
    }

    @Test
    public void testScopedImportMapRoundTrip() {
        Imports original = new Imports(Map.of("lit", "/lit/index.js"),
                new Scopes().addMapping("/package-a/", "utils", "/x.js")
                        .addMapping("/package-b/", "utils", "/y.js"));
        String json = ImportsDataBinding.toJson(original);
        Imports restored = ImportsDataBinding.toImports(json);

        assertEquals(
                original.getImports(),
                restored.getImports());

        assertEquals(
                original.getScopes().getScopes(),
                restored.getScopes().getScopes());
    }

    @Test
    public void testAggregateScopedArtifactsWithRoot(@TempDir Path tempDir) throws IOException {
        Path artifactA = tempDir.resolve("artifact-a");
        Path artifactB = tempDir.resolve("artifact-b");
        String scope = "/_static/package-a/1.0.0/";
        Imports importsA = new Imports(Map.of(), new Scopes().addMapping(scope, "utils", "/library-x/index.js"));
        Imports importsB = new Imports(Map.of(), new Scopes().addMapping(scope, "helpers", "/library-y/index.js"));

        writeImportMap(artifactA, importsA);
        writeImportMap(artifactB, importsB);

        Aggregator aggregator = new Aggregator(Set.of(artifactA.toUri().toURL(), artifactB.toUri().toURL()));
        Imports result = aggregator.aggregate("/node_modules/", false);
        Map<String, String> mappings = result.getScopes().getMappings("/node_modules" + scope);

        assertNotNull(mappings);
        assertEquals(2, mappings.size());
        assertEquals("/node_modules/library-x/index.js", mappings.get("utils"));
        assertEquals("/node_modules/library-y/index.js", mappings.get("helpers"));
    }

    private void writeImportMap(Path artifact, Imports imports) throws IOException {
        Path file = artifact.resolve(Location.IMPORTMAP_PATH);

        Files.createDirectories(file.getParent());
        Files.writeString(file, ImportsDataBinding.toJson(imports));
    }

    @Test
    public void testAggregateDoesNotMutateRegisteredScopes() {
        Aggregator aggregator = new Aggregator();
        aggregator.addScopedMapping("/package-a/", "utils", "/x.js");

        Imports first = aggregator.aggregate(false);
        first.getScopes().addMapping("/package-a/", "helpers", "/y.js");

        Imports second = aggregator.aggregate(false);
        assertFalse(second.getScopes().getMappings("/package-a/").containsKey("helpers"));
    }

    @Test
    public void testResetClearsScopes() {
        Aggregator aggregator = new Aggregator();
        aggregator.addScopedMapping("/package-a/", "utils", "/x.js");
        aggregator.reset();

        assertTrue(aggregator.aggregate(false).getScopes().isEmpty());
    }

    @Test
    public void testAggregateAsJsExcludesScopes() {
        Aggregator aggregator = new Aggregator();
        aggregator.addMapping("lit", "/lit/index.js");
        aggregator.addScopedMapping("/package-a/", "utils", "/x.js");

        String js = aggregator.aggregateAsJs(false);
        assertTrue(js.contains("/lit/index.js"));
        assertFalse(js.contains("/x.js"));
    }
}
