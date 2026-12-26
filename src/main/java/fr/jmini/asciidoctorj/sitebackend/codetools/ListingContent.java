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

package fr.jmini.asciidoctorj.sitebackend.codetools;

import org.asciidoctor.ast.Block;
import org.asciidoctor.jruby.ast.impl.NodeConverter;
import org.jruby.RubyObject;

/**
 * Called by the Ruby code to change the content of a code listing.
 *
 * @author Phillip Webb
 */
public final class ListingContent {

    private static final CodeFolding FOLDING = new CodeFolding();

    private ListingContent() {
    }

    /**
     * Convert the content of the given node before it is added to the HTML.
     * 
     * @param node the node to convert
     * @return the converted content
     */
    public static RubyObject content(RubyObject node) {
        Block listingBlock = (Block) NodeConverter.createASTNode(node);
        String content = (String) listingBlock.getContent();
        String converted = FOLDING.convert(listingBlock, (content != null) ? content : "");
        return node.getRuntime().newString(converted);
    }

}
