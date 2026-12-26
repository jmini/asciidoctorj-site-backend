/**
 * Since its version 11, highlight.js colours a text and drops the elements inside: the callouts, the
 * foldable parts, the links. This colours the text and keeps them.
 */

// A callout, an element, an entity or a character
const TOKENS =
  /<i class="conum"[^>]*><\/i><b>[^<]*<\/b>|<(?:"[^"]*"|[^">])*>|&[^;\s]+;|[^<]/gu;

const ENTITIES = { "&amp;": "&", "&lt;": "<", "&gt;": ">", "&nbsp;": "\u00a0" };

/**
 * @param html the content of the code element, as the browser gives it
 * @param colour gives the HTML of a text, with only span elements
 */
export function highlightHtml(html, colour) {
  const tokens = html.match(TOKENS) || [];
  const text = tokens
    .filter((token) => !isMarkup(token))
    .map((token) => ENTITIES[token] || token)
    .join("");
  const coloured = colour(text).match(TOKENS) || [];
  const open = [];
  let result = "";
  let index = 0;

  function copySpans(onlyClosing) {
    while (
      index < coloured.length &&
      isMarkup(coloured[index]) &&
      (!onlyClosing || coloured[index].startsWith("</"))
    ) {
      const span = coloured[index++];
      if (span.startsWith("</")) {
        open.pop();
      } else {
        open.push(span);
      }
      result += span;
    }
  }

  for (const token of tokens) {
    if (isMarkup(token)) {
      // An element can start in a coloured part and end in another one: the part is cut in two
      result += "</span>".repeat(open.length) + token + open.join("");
    } else {
      copySpans(false);
      result += token;
      index++;
      copySpans(true);
    }
  }
  return result;
}

function isMarkup(token) {
  return token.length > 1 && token.startsWith("<");
}
