/*
 * Copyright 2021 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the 'License');
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an 'AS IS' BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import highlightJs from 'highlight.js/lib/core';
import asciidoc from 'highlight.js/lib/languages/asciidoc';
import bash from 'highlight.js/lib/languages/bash';
import css from 'highlight.js/lib/languages/css';
import diff from 'highlight.js/lib/languages/diff';
import dockerfile from 'highlight.js/lib/languages/dockerfile';
import dos from 'highlight.js/lib/languages/dos';
import gradle from 'highlight.js/lib/languages/gradle';
import groovy from 'highlight.js/lib/languages/groovy';
import http from 'highlight.js/lib/languages/http';
import java from 'highlight.js/lib/languages/java';
import javascript from 'highlight.js/lib/languages/javascript';
import json from 'highlight.js/lib/languages/json';
import kotlin from 'highlight.js/lib/languages/kotlin';
import markdown from 'highlight.js/lib/languages/markdown';
import nix from 'highlight.js/lib/languages/nix';
import powershell from 'highlight.js/lib/languages/powershell';
import properties from 'highlight.js/lib/languages/properties';
import ruby from 'highlight.js/lib/languages/ruby';
import scala from 'highlight.js/lib/languages/scala';
import shell from 'highlight.js/lib/languages/shell';
import sql from 'highlight.js/lib/languages/sql';
import xml from 'highlight.js/lib/languages/xml';
import yaml from 'highlight.js/lib/languages/yaml';

(function () {
  'use strict';


  highlightJs.registerLanguage('asciidoc', asciidoc);
  highlightJs.registerLanguage('bash', bash);
  highlightJs.registerLanguage('css', css);
  highlightJs.registerLanguage('diff', diff);
  highlightJs.registerLanguage('dockerfile', dockerfile);
  highlightJs.registerLanguage('dos', dos);
  highlightJs.registerLanguage('gradle', gradle);
  highlightJs.registerLanguage('groovy', groovy);
  highlightJs.registerLanguage('http', http);
  highlightJs.registerLanguage('java', java);
  highlightJs.registerLanguage('javascript',javascript);
  highlightJs.registerLanguage('json', json);
  highlightJs.registerLanguage('kotlin', kotlin);
  highlightJs.registerLanguage('markdown', markdown);
  highlightJs.registerLanguage('nix', nix);
  highlightJs.registerLanguage('powershell', powershell);
  highlightJs.registerLanguage('properties', properties);
  highlightJs.registerLanguage('ruby', ruby);
  highlightJs.registerLanguage('scala', scala);
  highlightJs.registerLanguage('shell', shell);
  highlightJs.registerLanguage('sql', sql);
  highlightJs.registerLanguage('xml', xml);
  highlightJs.registerLanguage('yaml', yaml);

  highlightJs.configure({ignoreUnescapedHTML: true});

  for(const codeElement of document.querySelectorAll('pre.highlight > code')) {
    highlightJs.highlightBlock(codeElement);
  }

})();
