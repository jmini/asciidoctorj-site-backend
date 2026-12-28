package fr.jmini.asciidoctorj.sitebackend.testsupport;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.asciidoctor.Asciidoctor;
import org.asciidoctor.Attributes;
import org.asciidoctor.AttributesBuilder;
import org.asciidoctor.Options;
import org.asciidoctor.OptionsBuilder;
import org.asciidoctor.SafeMode;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

/**
 * Creates pages with the backend.
 */
public final class Site {

    private static final Asciidoctor ASCIIDOCTOR = Asciidoctor.Factory.create();

    private Site() {
    }

    /**
     * Converts the text without writing a file.
     */
    public static String convert(String adoc, Map<String, Object> attributes) {
        return ASCIIDOCTOR.convert(adoc, options(attributes).standalone(true).toFile(false).build());
    }

    public static String convert(String adoc) {
        return convert(adoc, Map.of());
    }

    public static String convertWithHtml5(String adoc) {
        return ASCIIDOCTOR.convert(adoc, options(Map.of()).backend("html5").standalone(true).toFile(false).build());
    }

    public static Document page(String adoc, Map<String, Object> attributes) {
        return Jsoup.parse(convert(adoc, attributes));
    }

    /**
     * Writes a page and what it needs.
     *
     * @return the created file
     */
    public static Path write(String adoc, Path folder, Map<String, Object> attributes) {
        return write(adoc, folder, attributes, folder);
    }

    /**
     * With the base folder of Asciidoctor, as the Maven plugin.
     */
    public static Path write(String adoc, Path folder, Map<String, Object> attributes, Path baseFolder) {
        try {
            Files.createDirectories(folder);
            return convert(Files.writeString(folder.resolve("page.adoc"), adoc), attributes, baseFolder);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Converts a file next to it.
     *
     * @return the created file
     */
    public static Path convert(Path source, Map<String, Object> attributes, Path baseFolder) {
        ASCIIDOCTOR.convertFile(source.toFile(), options(attributes).toDir(source.getParent().toFile()).baseDir(baseFolder.toFile()).build());
        return source.resolveSibling(source.getFileName().toString().replace(".adoc", ".html"));
    }

    private static OptionsBuilder options(Map<String, Object> attributes) {
        AttributesBuilder builder = Attributes.builder();
        attributes.forEach(builder::attribute);
        return Options.builder().backend("jmini-html").safe(SafeMode.UNSAFE).attributes(builder.build());
    }
}
