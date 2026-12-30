# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

`fr.jmini.asciidoctorj:site-backend`: the Asciidoctor backend `jmini-html`, for documentation sites. Public repository.
A fork of `spring-io/spring-asciidoctor-backends` (remote `upstream`), without its branding: never add the name or the logo of Spring to the output.

**Read `docs/adr/` before changing what a record covers.** Correct or complete a record when the code evolves, without changing its decision. A changed decision is a new record that supersedes the old one, except if it is not in a release yet.

The convention plugins [`fr.jmini.gradle.*`](https://jmini.github.io/gradle-conventions/) have the usual parts of the build (Java, format, publication, documentation, release), `build.gradle` has only the gem and its assets. The versions are in `gradle/libs.versions.toml`.

## Commands

```
./gradlew build                                    # compile + all the tests (what CI runs)
./gradlew spotlessApply                            # format the Java code, checked by build
./gradlew test -PasciidoctorjVersion=3.1.0         # another AsciidoctorJ, CI has the list
./gradlew testScripts                              # only the tests of the scripts, with node --test
./gradlew asciidoctor                              # docs/ -> build/docs/html5/index.html, rendered with this backend
```

`docs/features.adoc` shows all the features: look at it in both themes after a change of the CSS or the scripts.

## Content

`docs/architecture.adoc` explains how a page is made, and what is in the jar.

| Folder | Content |
|---|---|
| `src/main/ruby` | The converter: extends the one of Asciidoctor, wraps the body in `body_template.html`, writes the assets |
| `src/main/java` | The registration, and the folding of the code, called by the converter |
| `src/main/css`, `src/main/js` | Bundled by esbuild into `css/site.css`, `js/setup.js` (in the head) and `js/site.js` |

The jar contains the converter as an installed gem (`gems/`, `specifications/`), next to the gems `asciidoctor-tabs` and `asciidoctor-reducer`: the task `gem` creates this layout.

## Documentation

- A reader can start with any page of `docs/`, except the decision records. Its first lines say what the page is for, and what Asciidoctor, a backend and `jmini-html` are, in one or two sentences, with an example or a diagram if it helps. The details are links, not copies.
- Name the things, do not number the steps.
- One word for one thing: the _navigation_ is in the banner, the _left menu_ has the headings of the page, the _home page_ is the `index` of the site.
- A decision record starts with its status and its date. The words that it needs are defined at the start of its section "Context". It does not present the project: `docs/adr/index.adoc` does.
- `docs/user-guide.adoc` has nothing optional: an attribute or an option goes to `docs/configuration.adoc`, the content of a page to `docs/features.adoc`.

## Rules

- `docs/` is also the test site: `adr/` checks a subfolder, `spring-style-guide.adoc` a long page. This last one is a text of the original project, do not correct it.
- A site needs the dependency, the name of the backend and a title. Do not add a required setting.
- `js/site/merge.js` puts back the elements which highlight.js 11 removes. Its tests need no browser: keep the DOM out of it.
- The attributes, their default values, the syntax, the CSS variables and the selector `html.dark-theme` are the public API (ADR 3).
- The page must be readable without scripts.
- Keep the copyright of a file which comes from the original project, and its line _Changed in_. `asciidoctor.css` is under MPL 2.0.
