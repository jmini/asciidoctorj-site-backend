package fr.jmini.asciidoctorj.sitebackend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.jsoup.Jsoup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import fr.jmini.asciidoctorj.sitebackend.testsupport.Site;

class LlmsFilesTests {

    @TempDir
    Path folder;

    @BeforeEach
    void site() throws IOException {
        file("_nav.adoc", """
                * xref:guide.adoc[User guide]
                * Project
                ** xref:adr/index.adoc[Decisions & more]
                ** https://example.com/a[GitHub]
                """);
        file("index.adoc", "= Fish\n\nThe *best* fish & chips.\n\nMore text.");
        file("guide.adoc", """
                = Guide
                :description: How to start with {product}
                :code: Example.java

                Version {project-version}

                ifdef::unknown[Hidden]

                [source,java]
                ----
                include::{code}[tag=main]
                ----
                """);
        file("Example.java", "class Example {\n    // tag::main[]\n    int a;\n    // end::main[]\n}\n");
        file("adr/index.adoc", "= Decisions\n\ninclude::list.txt[]");
        file("adr/list.txt", "The list");
        file("adr/0001-first.adoc", "= 1. The first decision");
    }

    @Test
    void listOfThePages() throws IOException {
        convert(Map.of());

        assertThat(read("llms.txt")).isEqualTo("""
                # Fish & Chips

                > The best fish & chips.

                The text of the pages in one file, in AsciiDoc: [llms-full.txt](llms-full.txt)

                ## Pages

                - [Fish](index.html)
                - [User guide](guide.html): How to start with Fish

                ## Project

                - [Decisions & more](adr/index.html)
                - [GitHub](https://example.com/a)
                """);
    }

    @Test
    void textOfThePages() throws IOException {
        convert(Map.of());

        assertThat(read("llms-full.txt")).isEqualTo("""
                // Page: index.html
                = Fish

                The *best* fish & chips.

                More text.

                // Page: guide.html
                :product: Fish
                :project-version: 1.2.3
                = Guide
                :description: How to start with {product}
                :code: Example.java

                Version {project-version}


                [source,java]
                ----
                    int a;
                ----

                // Page: adr/index.html
                = Decisions

                The list
                """);
    }

    @Test
    void includesAreRelativeToTheBaseFolder() throws IOException {
        file("adr/index.adoc", "= Decisions\n\ninclude::adr/list.txt[]");
        convert(Map.of());

        assertThat(read("llms-full.txt")).contains("The list").doesNotContain("Unresolved");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            !Project                        | index.html guide.html
            !GitHub                         | index.html guide.html adr/index.html
            !adr/*.adoc                     | index.html guide.html https://example.com/a
            !Project, adr/*.adoc            | index.html guide.html adr/0001-first.html adr/index.html
            Decisions & more, User guide    | adr/index.html guide.html
            adr/0001-first.adoc             | adr/0001-first.html
            """)
    void pagesOfTheList(String value, String expected) throws IOException {
        convert(Map.of("llms-pages", value));

        assertThat(read("llms.txt").lines().filter(l -> l.startsWith("- ")).map(l -> l.replaceAll(".*\\]\\(([^)]*)\\).*", "$1"))).containsExactly(expected.split(" "));
    }

    @Test
    void pageOutsideOfTheNavigation() throws IOException {
        convert(Map.of("llms-pages", "adr/0001-first.adoc"));

        assertThat(read("llms.txt")).endsWith("## Other pages\n\n- [1. The first decision](adr/0001-first.html)\n");
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            !Project                 | index.html guide.html
            !index.adoc              | guide.html adr/index.html
            User guide               | guide.html
            index.adoc, adr/*.adoc   | index.html adr/0001-first.html adr/index.html
            """)
    void pagesOfTheText(String value, String expected) throws IOException {
        convert(Map.of("llms-full-pages", value));

        assertThat(read("llms-full.txt").lines().filter(l -> l.startsWith("// Page: ")).map(l -> l.substring(9))).containsExactly(expected.split(" "));
    }

    @Test
    void noText() throws IOException {
        convert(Map.of("llms-full-pages", ""));

        assertThat(folder.resolve("llms-full.txt")).doesNotExist();
        assertThat(read("llms.txt")).doesNotContain("llms-full.txt");
    }

    @Test
    void noList() throws IOException {
        Path page = convert(Map.of("llms-pages", ""));

        assertThat(folder.resolve("llms.txt")).doesNotExist();
        assertThat(folder.resolve("llms-full.txt")).exists();
        assertThat(Jsoup.parse(Files.readString(page)).select("link[rel=describedby]")).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({ "llms-pages, !Projet, Projet", "llms-full-pages, other.adoc, other.adoc" })
    void unknownPage(String attribute, String value, String name) {
        assertThatThrownBy(() -> convert(Map.of(attribute, value))).hasStackTraceContaining(attribute + ": '" + name + "' is neither in the navigation nor a page");
    }

    @Test
    void thePagesLinkToTheList() throws IOException {
        Path page = Site.convert(folder.resolve("adr/index.adoc"), Map.of("site-nav", "_nav.adoc", "site-root", ".."), folder.resolve("adr"));

        assertThat(Jsoup.parse(Files.readString(page)).select("link[rel=describedby]").attr("href")).isEqualTo("../llms.txt");
        assertThat(folder.resolve("llms.txt")).doesNotExist();
        assertThat(folder.resolve("adr/llms.txt")).doesNotExist();
    }

    @Test
    void nothingWithoutNavigation() throws IOException {
        Path page = Site.convert(folder.resolve("index.adoc"), Map.of(), folder);

        assertThat(folder.resolve("llms.txt")).doesNotExist();
        assertThat(folder.resolve("llms-full.txt")).doesNotExist();
        assertThat(Files.readString(page)).doesNotContain("describedby");
    }

    private Path convert(Map<String, Object> attributes) {
        Map<String, Object> all = new HashMap<>(Map.of("site-title", "Fish & Chips", "site-nav", "_nav.adoc", "project-version", "1.2.3", "product", "Fish"));
        all.putAll(attributes);
        return Site.convert(folder.resolve("index.adoc"), all, folder);
    }

    private void file(String name, String text) throws IOException {
        Path file = folder.resolve(name);
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }

    private String read(String name) throws IOException {
        return Files.readString(folder.resolve(name));
    }
}
