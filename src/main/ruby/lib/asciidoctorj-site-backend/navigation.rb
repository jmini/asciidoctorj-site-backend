# coding: utf-8

require "pathname"

# The navigation of the site, in the banner of each page. The attribute site-nav has the path of its file, from the
# main folder of the sources: a list with one or two levels.
class SiteNavigation
  LINK = /\A<a href="([^"]*)"[^>]*>(.*)<\/a>\z/m
  EXTERNAL = /\A(?:[a-z][a-z0-9+.-]*:|\/\/|\/)/i

  # Asciidoctor adds them to the attributes of the build. With docname, a link to the page itself is only "#"
  PAGE_ATTRIBUTES = %w[docname docfile docdir docfilesuffix]

  # source is the path of the page without its extension, href the link to it from the page which is converted
  Link = Struct.new(:text, :href, :source)
  Group = Struct.new(:text, :links)

  attr_reader :entries

  def self.file?(document)
    !document.attr("site-nav", "").empty?
  end

  def self.to_html(document, site_root)
    file?(document) ? new(document, site_root, document.attr("site-nav")).to_html : ""
  end

  # Without the ones of the page
  def self.build_attributes(document)
    (document.options[:attributes] || {}).to_h.reject { |name, _| PAGE_ATTRIBUTES.include? name.to_s }
  end

  def initialize(document, site_root, file)
    # docdir is the base folder if there is one: with Maven, the folder of all the sources
    folder = document.attr?("docfile") ? File.dirname(document.attr("docfile")) : document.attr("docdir").to_s
    @sources = File.expand_path site_root, folder
    @page = relative_source File.join(folder, document.attr("docname").to_s)
    @site_root = site_root
    @file = File.expand_path file, @sources
    fail_with "the file does not exist#{missing_site_root document, folder, file}" unless File.file? @file
    @entries = read(document)
  end

  def to_html
    current = current_source
    entries = @entries.map do |entry|
      next "<li>#{link_to_html entry, current}</li>" if entry.is_a? Link
      active = entry.links.any? { |link| link.source && link.source == current }
      %(<li><details><summary#{active ? ' class="current"' : ""}>#{entry.text}</summary>
<ul>
#{entry.links.map { |link| "<li>#{link_to_html link, current}</li>" }.join("\n")}
</ul></details></li>)
    end
    %(<button id="toggle-nav" type="button" aria-expanded="false" aria-controls="site-nav">Menu</button>
<nav id="site-nav" aria-label="Site"><ul>
#{entries.join("\n")}
</ul></nav>)
  end

  private

  # Only the Gradle plugin tells that a page is in a subfolder. Without site-root, the file is searched next to the page
  def missing_site_root(document, folder, file)
    return "" if document.attr?("site-root") || document.attr?("gradle-relative-srcdir")
    page_folder = Pathname.new File.expand_path(folder)
    sources = page_folder.ascend.drop(1).find { |parent| File.file? File.expand_path(file, parent.to_s) }
    return "" unless sources
    ". There is one in #{sources}: if this is the folder of the sources, add ':site-root: #{sources.relative_path_from page_folder}' under the title of the page"
  end

  # The attributes are the ones of the build, so the navigation is the same on all the pages
  def read(document)
    navigation = Asciidoctor.load File.read(@file, encoding: "UTF-8"), safe: document.safe, backend: "html5",
        base_dir: File.dirname(@file), attributes: self.class.build_attributes(document)
    lists = navigation.blocks.select { |block| block.context == :ulist }
    fail_with "it has no list" if lists.empty?
    lists.flat_map(&:items).map { |item| entry item }
  end

  def entry(item)
    children = sub_items item
    return link(item) if children.empty?
    fail_with "'#{plain item.text}' has entries, it can not be a link" if item.text.match? LINK
    children.each { |child| fail_with "more than two levels in '#{plain child.text}'" unless sub_items(child).empty? }
    Group.new item.text, children.map { |child| link child }
  end

  def sub_items(item)
    item.blocks.select { |block| block.context == :ulist }.flat_map(&:items)
  end

  def link(item)
    match = item.text.match LINK
    fail_with "'#{plain item.text}' is not a link" unless match
    href, text = match[1], match[2]
    return Link.new text, href, nil if href.match? EXTERNAL
    path, fragment = href.split "#", 2
    target = relative_source File.expand_path(path, File.dirname(@file))
    source = target.delete_suffix File.extname(target)
    fail_with "the page '#{source}.adoc' does not exist" if page?(target) && !File.file?(File.join(@sources, "#{source}.adoc"))
    path = @site_root == "." ? target : "#{@site_root}/#{target}"
    Link.new text, fragment ? "#{path}##{fragment}" : path, source
  end

  # A link to a folder or to an image is not checked: it can be added after the conversion
  def page?(target)
    @checked ||= File.read(@file, encoding: "UTF-8").scan(/xref:([^\[#]+)\.adoc/).flatten.map do |path|
      relative_source File.expand_path(path, File.dirname(@file))
    end
    @checked.include? target.delete_suffix(File.extname(target))
  end

  def relative_source(path)
    Pathname.new(File.expand_path(path)).relative_path_from(Pathname.new(@sources)).to_s
  end

  # The page, or the index of its folder if only this one is in the navigation
  def current_source
    sources = @entries.flat_map { |entry| entry.is_a?(Group) ? entry.links : [entry] }.map(&:source).compact
    return @page if sources.include? @page
    folder = File.dirname @page
    until folder == "." || folder.start_with?("..")
      index = "#{folder}/index"
      return index if sources.include? index
      folder = File.dirname folder
    end
    nil
  end

  def link_to_html(link, current)
    state = if link.source.nil? || link.source != current then ""
            elsif link.source == @page then ' class="current" aria-current="page"'
            else ' class="current" aria-current="true"'
            end
    %(<a href="#{link.href}"#{state}>#{link.text}</a>)
  end

  def plain(text)
    text.gsub(/<[^>]*>/, "")
  end

  def fail_with(message)
    raise ArgumentError, "Navigation of the site, #{@file}: #{message}"
  end
end
