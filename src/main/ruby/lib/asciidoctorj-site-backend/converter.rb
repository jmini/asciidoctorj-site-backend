#
# Copyright 2021 the original author or authors.
# Changed in https://github.com/jmini/asciidoctorj-site-backend
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

# coding: utf-8

require "asciidoctor/converter"
require "asciidoctor/converter/html5"
require "fileutils"

begin
  require "java"
rescue LoadError
end

class SiteHtml5Converter
  include Asciidoctor
  include Asciidoctor::Converter
  include Asciidoctor::Writer

  register_for "jmini-html"

  def initialize(backend, opts = {})
    super
    @htmlConverter = DelegateHtml5Converter.new(backend, opts)
    syntax = opts[:htmlsyntax] == "xml" ? "xml" : "html"
    init_backend_traits basebackend: "html", filetype: "html", htmlsyntax: syntax, outfilesuffix: ".html", supports_templates: true
  end

  def convert(node, transform = node.node_name, opts = nil)
    if transform == "document"
      configure_node_attrs node
      @index = node if LlmsFiles.index? node, @site_root
      return postprocess(node, @htmlConverter.convert(node, transform, opts))
    end
    if transform == "listing"
      return convert_listing node
    end
    return @htmlConverter.convert(node, transform, opts)
  end

  def write(output, target)
    File.write target, output, mode: "w:UTF-8"
    write_assets File.join(File.dirname(target), @site_root), output
    LlmsFiles.new(@index).write File.dirname(target) if @index
  end

  # The assets are in the folder of the site: the path from a page to a file in it.
  def self.site_path(node, file)
    root = site_root node
    root == "." ? file : "#{root}/#{file}"
  end

  # The path from a page to the folder of the site. The Gradle plugin gives the opposite path.
  def self.site_root(node)
    root = node.attr "site-root"
    return root.empty? ? "." : root.chomp("/") if root
    folders = node.attr("gradle-relative-srcdir", "").split(/[\/\\]/) - ["", "."]
    folders.empty? ? "." : folders.map { ".." }.join("/")
  end

  private

  LIB_DIR = File.dirname(File.expand_path(__FILE__))
  ASSETS_DIR = File.join(LIB_DIR, "../../data/assets")
  BODY_TEMPLATE = File.read(File.join(LIB_DIR, "body_template.html"), encoding: "UTF-8")

  # The style sheets which site.css replaces
  REPLACED_STYLESHEETS = /<link rel="stylesheet" href="[^"]*(?:asciidoctor-tabs|font-awesome|(?:coderay|pygments|rouge)-[\w-]+)\.css"[^>]*>\R?/

  TABS_SCRIPT = /<script src="[^"]*asciidoctor-tabs\.js"[^>]*><\/script>\R?/
  TABS_LIST = /<div class="[^"]*\btablist\b/

  # An icon of the page. The backend has its own ones for the admonitions and the check lists.
  FONT_AWESOME_ICON = /<i class="fa fa-(?!check-square-o"|square-o")/

  def configure_node_attrs(node)
    @site_root = self.class.site_root node
    node.set_attr "sectanchors"
    node.set_attr "linkcss"
    node.set_attr "stylesdir", self.class.site_path(node, "css")
    node.set_attr "scriptsdir", self.class.site_path(node, "js")
    node.set_attr "stylesheet", "site.css"
    node.set_attr "icons", "font"
    node.remove_attr "iconfont-remote"
    node.remove_attr "copycss"
  end

  def postprocess(node, html)
    html = html.gsub(REPLACED_STYLESHEETS, "")
    html = html.gsub(TABS_SCRIPT, "") unless html.match? TABS_LIST
    if html.match? FONT_AWESOME_ICON
      html = html.sub("</head>", %(<link rel="stylesheet" href="#{self.class.site_path node, "css/font-awesome.css"}">\n</head>))
    end
    if LlmsFiles.list? node
      html = html.sub("</head>", %(<link rel="describedby" href="#{self.class.site_path node, LlmsFiles::LIST}">\n</head>))
    end
    match = html.match(/^(.*<body.*?>)(.*)(<\/body>.*)$/m)
    body = BODY_TEMPLATE % { site_title: site_title(node), site_nav: SiteNavigation.to_html(node, self.class.site_root(node)), body: match[2] }
    return match[1] + body + match[3]
  end

  def site_title(node)
    title = node.attr "site-title"
    return "" if title.nil? || title.empty?
    %(<a id="site-title" href="#{self.class.site_path node, "index.html"}">#{node.sub_specialchars title}</a>)
  end

  def write_assets(location, html)
    copy_asset "css/site.css", location
    copy_asset "img/octicons-16.svg", location
    copy_asset "js/setup.js", location
    copy_asset "js/site.js", location
    copy_asset "js/asciidoctor-tabs.js", location if html.match? TABS_SCRIPT
    if html.match? FONT_AWESOME_ICON
      copy_asset "css/font-awesome.css", location
      copy_asset "fonts/fontawesome-webfont.woff2", location
    end
  end

  def copy_asset(name, location)
    target = File.join(location, name)
    FileUtils.mkdir_p File.dirname(target)
    FileUtils.cp File.join(ASSETS_DIR, name), target
  end

  def convert_listing(node)
    nowrap = (node.option? "nowrap") || !(node.document.attr? "prewrap")
    if node.style == "source"
      lang = node.attr "language"
      pre_open = %(<pre class="highlight#{nowrap ? " nowrap" : ""}"><code#{lang ? %[ class="language-#{lang}" data-lang="#{lang}"] : ""}>)
      pre_close = "</code></pre>"
    else
      pre_open = %(<pre#{nowrap ? ' class="nowrap"' : ""}>)
      pre_close = "</pre>"
    end
    id_attribute = node.id ? %( id="#{node.id}") : ""
    title_element = node.title? ? %(<div class="title">#{node.captioned_title}</div>\n) : ""
    %(<div#{id_attribute} class="listingblock#{(role = node.role) ? " #{role}" : ""}">
#{title_element}<div class="content">
#{pre_open + (convert_listing_content(node) || "") + pre_close}
</div>
</div>)
  end

  def convert_listing_content(node)
    begin
      return Java::FrJminiAsciidoctorjSitebackendCodetools::ListingContent.content node
    rescue NameError
      return node.content
    end
  end
end

class DelegateHtml5Converter < Asciidoctor::Converter::Html5Converter
  def convert_outline(node, opts = {})
    outline = super
    outline = page_title(node) + outline.to_s if node.node_name == "document"
    if node.node_name == "document" && node.attr("docname") != "index" && node.attr("site-nav", "").empty?
      index_href = node.attr "index-link", "index.html"
      outline = %(<span id="back-to-index"><a href="#{index_href}">Back to index</a></span>) + outline
    end
    return outline
  end

  # The first entry of the menu, a link to the top of the page
  def page_title(node)
    return "" if node.noheader || node.notitle || !node.header?
    title = node.header.title.gsub(/<\/?a\b[^>]*>/, "")
    %(<span id="toc-page-title"><a href="#">#{title}</a></span>)
  end
end
