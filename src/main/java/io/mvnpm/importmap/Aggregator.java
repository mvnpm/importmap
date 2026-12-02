package io.mvnpm.importmap;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLConnection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import io.mvnpm.importmap.model.Imports;
import io.mvnpm.importmap.model.Scopes;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * Scans the classpath and create an aggregation of all generated import maps
 *
 * @author Phillip Kruger (phillip.kruger@gmail.com)
 */
public class Aggregator {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, String> userProvidedImports = new HashMap<>();
    private final Scopes userProvidedScopes = new Scopes();
    private final Set<URL> userProvidedJarUrls = new HashSet<>();

    public Aggregator() {
    }

    public Aggregator(Set<URL> urls) {
        this.userProvidedJarUrls.addAll(urls);
    }

    public Aggregator(Map<String, String> importMapings) {
        this.userProvidedImports.putAll(importMapings);
    }

    public Aggregator(Set<URL> urls, Map<String, String> importMapings) {
        this.userProvidedJarUrls.addAll(urls);
        this.userProvidedImports.putAll(importMapings);
    }

    public void addMapping(String key, String value) {
        userProvidedImports.put(key, value);
    }

    public void addMappings(Map<String, String> all) {
        userProvidedImports.putAll(all);
    }

    public void addScopedMapping(String scope, String key, String value) {
        userProvidedScopes.addMapping(scope, key, value);
    }

    public void addScopedMappings(String scope, Map<String, String> mappings) {
        userProvidedScopes.addMappings(scope, mappings);
    }

    public void addScopes(Scopes scopes) {
        userProvidedScopes.merge(scopes);
    }

    public void addJarUrl(URL url) {
        userProvidedJarUrls.add(url);
    }

    public void addJarUrls(Set<URL> urls) {
        userProvidedJarUrls.addAll(urls);
    }

    public Imports aggregate() {
        return aggregate(true);
    }

    public Imports aggregate(boolean scanClassPath) {
        return aggregate("", scanClassPath);
    }

    public Imports aggregate(String root) {
        return aggregate(root, true);
    }

    public Imports aggregate(String root, boolean scanClassPath) {
        if (root.endsWith("/")) {
            root = root.substring(0, root.length() - 1);
        }

        Map<String, String> allimports = new HashMap<>(userProvidedImports);
        Imports provided = scanUserProviderUrls(root);

        allimports.putAll(provided.getImports());

        Scopes allscopes = new Scopes().merge(userProvidedScopes).merge(provided.getScopes());
        if (scanClassPath) {
            Imports classPathImports = scanClassPath(root);

            allimports.putAll(classPathImports.getImports());
            allscopes.merge(classPathImports.getScopes());
        }

        return new Imports(allimports, allscopes);
    }

    public String aggregateAsJson() {
        return aggregateAsJson(true);
    }

    public String aggregateAsJs() {
        return aggregateAsJs(true);
    }

    public String aggregateAsJson(boolean scanClassPath) {
        return aggregateAsJson("", scanClassPath);
    }

    public String aggregateAsJs(boolean scanClassPath) {
        return aggregateAsJs("", scanClassPath);
    }

    public String aggregateAsJson(String root) {
        return aggregateAsJson(root, true);
    }

    public String aggregateAsJs(String root) {
        return aggregateAsJs(root, true);
    }

    public String aggregateAsJson(String root, boolean scanClassPath) {
        try {
            Imports i = aggregate(root, scanClassPath);
            return this.objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(i);
        } catch (JacksonException ex) {
            throw new RuntimeException(ex);
        }
    }

    public String aggregateAsJson(Imports imports) {
        try {
            return this.objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(imports);
        } catch (JacksonException ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * Generates side-effect imports from global import mappings.
     *
     * Scoped mappings are intentionally excluded because their
     * resolution depends on the importing module's URL.
     */
    public String aggregateAsJs(String root, boolean scanClassPath) {

        Imports i = aggregate(root, scanClassPath);
        Map<String, String> imports = i.getImports();

        try (StringWriter sw = new StringWriter()) {

            for (Map.Entry<String, String> e : imports.entrySet()) {
                sw.write("import '" + e.getValue() + "';");
                sw.write("\n");
            }
            return sw.toString();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    public void reset() {
        this.userProvidedImports.clear();
        this.userProvidedScopes.clear();
        this.userProvidedJarUrls.clear();
    }

    private static Scopes applyRoot(Scopes scopes, String root) {
        Scopes result = new Scopes();
        scopes.getScopes().forEach((scope, mappings) -> mappings
                .forEach((key, value) -> result.addMapping(root + scope, key, root + value)));

        return result;
    }

    private Imports scanImportMaps(Enumeration<URL> resources, String root) throws IOException {
        Map<String, String> imports = new HashMap<>();
        Scopes scopes = new Scopes();

        while (resources.hasMoreElements()) {
            URL importmapFile = resources.nextElement();

            try (InputStream input = getInputStream(importmapFile)) {
                Imports importsForPackage = objectMapper.readValue(input, Imports.class);

                importsForPackage.getImports().forEach((key, value) -> imports.put(key, root + value));
                scopes.merge(applyRoot(importsForPackage.getScopes(), root));
            }
        }

        return new Imports(imports, scopes);
    }

    private Imports scanUserProviderUrls(String root) {
        if (userProvidedJarUrls.isEmpty()) {
            return new Imports();
        }

        try (URLClassLoader urlClassLoader = new URLClassLoader(userProvidedJarUrls.toArray(new URL[] {}))) {
            Enumeration<URL> resources = urlClassLoader.getResources(Location.IMPORTMAP_PATH);
            return scanImportMaps(resources, root);
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not aggregate importmaps from set of urls", ex);
        }
    }

    private Imports scanClassPath(String root) {
        try {
            Enumeration<URL> resources = Thread.currentThread().getContextClassLoader()
                    .getResources(Location.IMPORTMAP_PATH);

            return scanImportMaps(resources, root);
        } catch (IOException ex) {
            throw new UncheckedIOException(
                    "Could not aggregate importmaps from classpath",
                    ex);
        }
    }

    /**
     * Using setUseCaches(false) makes sure we don't keep the jar files opened after
     * closing them.
     */
    private static InputStream getInputStream(URL importmapFile) throws IOException {
        URLConnection importmapURLConnection = importmapFile.openConnection();
        importmapURLConnection.setUseCaches(false);
        return importmapURLConnection.getInputStream();
    }
}
