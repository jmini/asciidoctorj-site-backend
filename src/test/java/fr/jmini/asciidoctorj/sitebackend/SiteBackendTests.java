package fr.jmini.asciidoctorj.sitebackend;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import fr.jmini.asciidoctorj.sitebackend.testsupport.Site;

class SiteBackendTests {

    private static final String TABS = """
            = Page

            [tabs]
            ====
            Maven::
            +
            First

            Gradle::
            +
            Second
            ====
            """;

    @TempDir
    Path folder;

    @Test
    void assetsAreNextToThePage() throws IOException {
        Path page = Site.write("= Page\n\nText", folder, Map.of());

        assertThat(files(folder)).containsExactly("css/site.css", "img/octicons-16.svg", "js/setup.js", "js/site.js", "page.adoc", "page.html");
        assertThat(links(page)).containsExactly("css/site.css", "js/setup.js", "js/site.js");
    }

    @Test
    void assetsAreInTheFolderOfTheSite() throws IOException {
        Path page = Site.write(TABS, folder.resolve("a/b"), Map.of("site-root", "../.."));

        assertThat(files(folder)).containsExactly("a/b/page.adoc", "a/b/page.html", "css/site.css", "img/octicons-16.svg", "js/asciidoctor-tabs.js", "js/setup.js", "js/site.js");
        assertThat(links(page)).containsExactly("../../css/site.css", "../../js/setup.js", "../../js/site.js", "../../js/asciidoctor-tabs.js");
    }

    @Test
    void gradleGivesTheFolderOfTheSite() throws IOException {
        Path page = Site.write("= Page", folder.resolve("a/b"), Map.of("gradle-relative-srcdir", "a/b"));

        assertThat(files(folder)).contains("css/site.css");
        assertThat(links(page)).contains("../../css/site.css");
    }

    @Test
    void gradleGivesADotForThePagesOfTheMainFolder() throws IOException {
        Path page = Site.write("= Page", folder, Map.of("gradle-relative-srcdir", "."));

        assertThat(links(page)).contains("css/site.css");
    }

    @Test
    void fontAwesomeIsOnlyWrittenForAnIcon() throws IOException {
        Path page = Site.write("= Page\n\nicon:github[]", folder, Map.of());

        assertThat(files(folder)).contains("css/font-awesome.css", "fonts/fontawesome-webfont.woff2");
        assertThat(links(page)).contains("css/font-awesome.css");
    }

    @Test
    void siteTitleIsInTheBanner() {
        Document page = Site.page("= Page", Map.of("site-title", "Fish & Chips", "site-root", ".."));

        assertThat(page.select("#banner a").outerHtml()).isEqualTo("<a id=\"site-title\" href=\"../index.html\">Fish &amp; Chips</a>");
    }

    @Test
    void noSiteTitle() {
        assertThat(Site.page("= Page", Map.of()).select("#site-title")).isEmpty();
    }

    @Test
    void tabsNeedNoOtherExtension() {
        Document page = Site.page(TABS, Map.of());

        assertThat(page.select(".tabs .tablist li").eachText()).containsExactly("Maven", "Gradle");
        assertThat(page.select(".tabs .tabpanel").eachText()).containsExactly("First", "Second");
    }

    @Test
    void theStyleSheetOfTheUserIsKept() throws IOException {
        Files.writeString(folder.resolve("docinfo.html"), "<link rel=\"stylesheet\" href=\"my.css\">");
        Path page = Site.write("= Page", folder, Map.of("docinfo", "shared"));

        assertThat(links(page)).contains("my.css");
    }

    @Test
    void calloutsAreInTheCode() {
        Document page = Site.page("[source,java]\n----\nint a; // <1>\n----\n<1> Text", Map.of());

        assertThat(page.select("pre.highlight code.language-java i.conum").attr("data-value")).isEqualTo("1");
    }

    @Test
    void anotherBackendIsNotChanged() {
        assertThat(Site.convertWithHtml5("= Page")).doesNotContain("site.js");
    }

    private static List<String> links(Path page) throws IOException {
        return org.jsoup.Jsoup.parse(Files.readString(page)).select("link[rel=stylesheet], script[src]").stream().map(e -> e.attr("href") + e.attr("src")).toList();
    }

    private static List<String> files(Path folder) throws IOException {
        try (Stream<Path> files = Files.walk(folder)) {
            return files.filter(Files::isRegularFile).map(f -> folder.relativize(f).toString().replace('\\', '/')).sorted().toList();
        }
    }
}
