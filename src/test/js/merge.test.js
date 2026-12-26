import assert from "node:assert/strict";
import { test } from "node:test";
import hljs from "highlight.js/lib/core";
import graphql from "highlight.js/lib/languages/graphql";
import java from "highlight.js/lib/languages/java";
import { highlightHtml } from "../../main/js/site/merge.js";

hljs.registerLanguage("java", java);
hljs.registerLanguage("graphql", graphql);

const highlight = (html, language) =>
  highlightHtml(html, (text) => hljs.highlight(text, { language }).value);
const withoutSpans = (html) => html.replace(/<\/?span[^>]*>/g, "");

test("colours a text without elements", () => {
  assert.equal(
    highlight("int a = 1;", "java"),
    '<span class="hljs-type">int</span> <span class="hljs-variable">a</span> <span class="hljs-operator">=</span> <span class="hljs-number">1</span>;'
  );
});

test("knows GraphQL", () => {
  assert.match(
    highlight("query { name }", "graphql"),
    /<span class="hljs-keyword">query<\/span>/
  );
});

test("keeps the callouts and does not give them to the highlighter", () => {
  const callout = '<i class="conum" data-value="1"></i><b>(1)</b>';
  const texts = [];
  const result = highlightHtml(`a ${callout}\nb`, (text) => {
    texts.push(text);
    return text;
  });
  assert.deepEqual(texts, ["a \nb"]);
  assert.equal(result, `a ${callout}\nb`);
});

test("cuts a coloured part which crosses an element", () => {
  const colour = (text) => `<span class="c">${text}</span>`;
  assert.equal(
    highlightHtml("ab<em>cd</em>", colour),
    '<span class="c">ab</span><em><span class="c">cd</span></em>'
  );
});

test("keeps the text and the elements of a real listing", () => {
  const html =
    '<span class="fold-block hide-when-folded">import java.util.List;\n\n</span><span class="fold-block">class A&lt;T&gt; {\n' +
    '  String s = "a &amp;&amp; b"; // <a href="https://example.com/?a>b">link</a>\n  /* é 😀\n  <mark>x</mark> */\n}</span>';
  const result = highlight(html, "java");
  assert.equal(withoutSpans(result), withoutSpans(html));
  assert.equal(result.match(/fold-block/g).length, 2);
  assert.equal(
    result.match(/<span/g).length,
    result.match(/<\/span>/g).length
  );
});
