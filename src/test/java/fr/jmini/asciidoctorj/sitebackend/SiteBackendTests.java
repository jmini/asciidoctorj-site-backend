package fr.jmini.asciidoctorj.sitebackend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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
    void navigationIsOnAllThePages() throws IOException {
        navigation("""
                * xref:guide.adoc[User guide]
                * Project
                ** xref:adr/index.adoc[Decisions]
                ** {repository}[GitHub]
                """);
        Map<String, Object> attributes = Map.of("site-nav", "_nav.adoc", "site-root", "..", "repository", "https://example.com/a", "toc", "left");

        Document page = Jsoup.parse(Files.readString(Site.write("= Page\n\n== One", folder.resolve("adr"), attributes)));

        assertThat(page.select("#site-nav a").eachAttr("href")).containsExactly("../guide.html", "../adr/index.html", "https://example.com/a");
        assertThat(page.select("#site-nav > ul > li > details > summary").eachText()).containsExactly("Project");
        // The page is not in the navigation, the index of its folder is
        assertThat(page.select("#site-nav .current").eachText()).containsExactly("Project", "Decisions");
        assertThat(page.select("#site-nav a.current").attr("aria-current")).isEqualTo("true");
        assertThat(page.select("#back-to-index")).isEmpty();
    }

    @Test
    void navigationShowsTheCurrentPage() throws IOException {
        navigation("* xref:page.adoc[This page]\n* xref:guide.adoc[User guide]");

        Document page = Jsoup.parse(Files.readString(Site.write("= Page", folder, Map.of("site-nav", "_nav.adoc"))));

        assertThat(page.select("#site-nav a[aria-current=page]").eachText()).containsExactly("This page");
        assertThat(page.select("#site-nav a").eachAttr("href")).containsExactly("page.html", "guide.html");
    }

    @Test
    void navigationWithABaseFolder() throws IOException {
        navigation("* xref:guide.adoc[User guide]");

        Path page = Site.write("= Page", folder.resolve("adr"), Map.of("site-nav", "_nav.adoc", "site-root", ".."), folder);

        assertThat(Jsoup.parse(Files.readString(page)).select("#site-nav a").eachAttr("href")).containsExactly("../guide.html");
    }

    @Test
    void noNavigation() {
        Document page = Site.page("= Page\n\n== One", Map.of("toc", "left"));

        assertThat(page.select("#site-nav, #toggle-nav")).isEmpty();
        assertThat(page.select("#back-to-index")).hasSize(1);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            * xref:other.adoc[Other]                                           | the page 'other.adoc' does not exist
            * Text                                                             | 'Text' is not a link
            * A\\n** B\\n*** xref:guide.adoc[Guide]                            | more than two levels in 'B'
            * xref:guide.adoc[Guide]\\n** xref:adr/index.adoc[Decisions]       | 'Guide' has entries, it can not be a link
            Text                                                               | it has no list
            """)
    void navigationWithAMistake(String text, String message) throws IOException {
        navigation(text.replace("\\n", "\n"));

        assertThatThrownBy(() -> Site.write("= Page", folder, Map.of("site-nav", "_nav.adoc"))).hasStackTraceContaining(message);
    }

    @Test
    void navigationWithoutItsFile() {
        assertThatThrownBy(() -> Site.write("= Page", folder, Map.of("site-nav", "_nav.adoc"))).hasStackTraceContaining("the file does not exist");
    }

    @Test
    void navigationOfAPageInASubfolderWithoutSiteRoot() throws IOException {
        navigation("* xref:guide.adoc[User guide]");

        assertThatThrownBy(() -> Site.write("= Page", folder.resolve("a/b"), Map.of("site-nav", "_nav.adoc"), folder))
                .hasMessageEndingWith("add ':site-root: ../..' under the title of the page");
    }

    @Test
    void navigationWithoutItsFileWithGradle() throws IOException {
        navigation("* xref:guide.adoc[User guide]");

        assertThatThrownBy(() -> Site.write("= Page", folder.resolve("a"), Map.of("site-nav", "_nav.adoc", "gradle-relative-srcdir", ".")))
                .hasMessageEndingWith("_nav.adoc: the file does not exist");
    }

    @Test
    void titleOfThePageIsInTheMenu() {
        Document page = Site.page("= The `code` of https://example.com[a page]\n\n== One\n\n=== Two", Map.of("toc", "left"));

        assertThat(page.select("#toc-page-title a").outerHtml()).isEqualTo("<a href=\"#\">The <code>code</code> of a page</a>");
        assertThat(page.select("#toc a").eachText()).containsExactly("Back to index", "The code of a page", "One", "Two");
    }

    @Test
    void hiddenTitleIsNotInTheMenu() {
        assertThat(Site.page("= Page\n:notitle:\n\n== One", Map.of("toc", "left")).select("#toc-page-title")).isEmpty();
        assertThat(Site.page("== One", Map.of("toc", "left")).select("#toc-page-title")).isEmpty();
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

    private void navigation(String text) throws IOException {
        Files.writeString(folder.resolve("_nav.adoc"), text);
        Files.writeString(folder.resolve("guide.adoc"), "= Guide");
        Files.writeString(Files.createDirectories(folder.resolve("adr")).resolve("index.adoc"), "= Decisions");
    }

    private static List<String> links(Path page) throws IOException {
        return Jsoup.parse(Files.readString(page)).select("link[rel=stylesheet], script[src]").stream().map(e -> e.attr("href") + e.attr("src")).toList();
    }

    private static List<String> files(Path folder) throws IOException {
        try (Stream<Path> files = Files.walk(folder)) {
            return files.filter(Files::isRegularFile).map(f -> folder.relativize(f).toString().replace('\\', '/')).sorted().toList();
        }
    }
}
