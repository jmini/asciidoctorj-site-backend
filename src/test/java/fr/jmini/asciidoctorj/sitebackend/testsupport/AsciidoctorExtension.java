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

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolutionException;
import org.junit.jupiter.api.extension.ParameterResolver;

/**
 * Gives to a test the page converted from {@code <class>_<method>.adoc}, and the content of {@code <class>_<method>_<parameter>.html}.
 *
 * @author Phillip Webb
 */
public class AsciidoctorExtension implements ParameterResolver {

    @Override
    public boolean supportsParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        Class<?> type = parameterContext.getParameter().getType();
        return type == ConvertedHtml.class || type == ExpectedHtml.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameterContext, ExtensionContext extensionContext) {
        String name = extensionContext.getRequiredTestClass().getSimpleName() + "_" + extensionContext.getRequiredTestMethod().getName();
        if (parameterContext.getParameter().getType() == ExpectedHtml.class) {
            return new ExpectedHtml(read(extensionContext, name + "_" + parameterContext.getParameter().getName() + ".html"));
        }
        return new ConvertedHtml(Site.convert(read(extensionContext, name + ".adoc")));
    }

    private static String read(ExtensionContext extensionContext, String file) {
        try (InputStream inputStream = extensionContext.getRequiredTestClass().getResourceAsStream(file)) {
            if (inputStream == null) {
                throw new ParameterResolutionException("Missing file " + file);
            }
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ParameterResolutionException("Can not read " + file, e);
        }
    }
}
