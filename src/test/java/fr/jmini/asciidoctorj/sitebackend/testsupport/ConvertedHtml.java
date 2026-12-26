/*
 * Copyright 2021-2023 the original author or authors.
 * Changed in https://github.com/jmini/asciidoctorj-site-backend
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package fr.jmini.asciidoctorj.sitebackend.testsupport;

import static org.assertj.core.api.Assertions.assertThat;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

/**
 * A page created by the backend.
 *
 * @author Phillip Webb
 * @see AsciidoctorExtension
 */
public class ConvertedHtml {

    private final Document document;

    public ConvertedHtml(String html) {
        this.document = Jsoup.parse(html);
    }

    public Document document() {
        return this.document;
    }

    public String getElementByTag(String tagName) {
        Elements elements = this.document.getElementsByTag(tagName);
        assertThat(elements).hasSize(1);
        return elements.get(0).html();
    }
}
