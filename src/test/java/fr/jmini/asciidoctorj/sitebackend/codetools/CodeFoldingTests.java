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

package fr.jmini.asciidoctorj.sitebackend.codetools;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import fr.jmini.asciidoctorj.sitebackend.testsupport.AsciidoctorExtension;
import fr.jmini.asciidoctorj.sitebackend.testsupport.ConvertedHtml;
import fr.jmini.asciidoctorj.sitebackend.testsupport.ExpectedHtml;

/**
 * Tests for {@link CodeFolding}.
 *
 * @author Phillip Webb
 */
@ExtendWith(AsciidoctorExtension.class)
class CodeFoldingTests {

    @Test
    void convertWhenHasFoldCommentReturnsFolded(ConvertedHtml html, ExpectedHtml expected) {
        assertThat(html.getElementByTag("code")).satisfies(expected);
    }

    @Test
    void convertWhenHasFoldCommentWithSpaceBeforeReturnsFolded(ConvertedHtml html, ExpectedHtml expected) {
        assertThat(html.getElementByTag("code")).satisfies(expected);
    }

    @Test
    void convertWhenHasFoldCommentWithSpaceAfterReturnsFolded(ConvertedHtml html, ExpectedHtml expected) {
        assertThat(html.getElementByTag("code")).satisfies(expected);
    }

    @Test
    void convertWhenHasFoldCommentWithAltReturnsFolded(ConvertedHtml html, ExpectedHtml expected) {
        assertThat(html.getElementByTag("code")).satisfies(expected);
    }

    @Test
    void convertWhenHasImportsReturnsFolded(ConvertedHtml html, ExpectedHtml expected) {
        assertThat(html.getElementByTag("code")).satisfies(expected);
    }

    @Test
    void convertWhenHasImportAndMultipleFoldComments(ConvertedHtml html, ExpectedHtml expected) {
        assertThat(html.getElementByTag("code")).satisfies(expected);
    }

    @Test
    void convertWhenHasImportFoldingDisabledAsDocumentAttributeReturnsUnfolded(ConvertedHtml html,
            ExpectedHtml expected) {
        assertThat(html.getElementByTag("code")).satisfies(expected);
    }

    @Test
    void convertWhenHasImportFoldingDisabledAsBlockAttributeReturnsUnfolded(ConvertedHtml html, ExpectedHtml expected) {
        assertThat(html.getElementByTag("code")).satisfies(expected);
    }

    @Test
    void convertWhenHasCodeFoldingDisabledAsDocumentAttributeReturnsUnfolded(ConvertedHtml html,
            ExpectedHtml expected) {
        assertThat(html.getElementByTag("code")).satisfies(expected);
    }

    @Test
    void convertWhenHasCodeFoldingDisabledAsBlockAttributeReturnsUnfolded(ConvertedHtml html, ExpectedHtml expected) {
        assertThat(html.getElementByTag("code")).satisfies(expected);
    }

    @Test
    void convertWhenFoldingIsTurnedOffOnTheLastLineReturnsFolded(ConvertedHtml html, ExpectedHtml expected) {
        assertThat(html.getElementByTag("code")).satisfies(expected);
    }

}
