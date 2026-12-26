/*
 * Copyright 2021-2022 the original author or authors.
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

import java.util.function.Consumer;

/**
 * An expected snippet of HTML.
 *
 * @author Phillip Webb
 * @see AsciidoctorExtension
 */
public class ExpectedHtml implements Consumer<String> {

    private final String expected;

    ExpectedHtml(String expected) {
        this.expected = expected;
    }

    @Override
    public void accept(String actual) {
        assertThat(actual).isEqualTo(this.expected);
    }

    public Consumer<String> whenIgnoringTrailingWhitespace() {
        return (actual) -> assertThat(actual.replaceAll("(?m)\\s+$", "")).isEqualTo(this.expected);
    }

}
