# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

`fr.jmini.asciidoctorj:site-backend`: the Asciidoctor backend `jmini-html`, for documentation sites. Public repository.
A fork of `spring-io/spring-asciidoctor-backends` (remote `upstream`), without its branding: never add the name or the logo of Spring to the output.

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

| Folder | Content |
|---|---|
| `src/main/ruby` | The converter: extends the one of Asciidoctor, wraps the body in `body_template.html`, writes the assets |
| `src/main/java` | The registration, and the folding of the code, called by the converter |
| `src/main/css`, `src/main/js` | Bundled by esbuild into `css/site.css`, `js/setup.js` (in the head) and `js/site.js` |

The jar contains the converter as an installed gem (`gems/`, `specifications/`), next to the gem `asciidoctor-tabs`: the task `gem` creates this layout.

## Rules

- A site needs the dependency, the name of the backend and a title. Do not add a required setting.
- `js/site/merge.js` puts back the elements which highlight.js 11 removes. Its tests need no browser: keep the DOM out of it.
- The page must be readable without scripts.
- Keep the copyright of a file which comes from the original project, and its line _Changed in_. `asciidoctor.css` is under MPL 2.0.
