# coding: utf-8

require "asciidoctor/reducer/api"

# The files for the programs which read the site, see https://llmstxt.org:
# llms.txt, a list of the pages, and llms-full.txt, the text of the pages in AsciiDoc with its includes.
# Both are written with the index of the site. By default they have the index and the pages of the
# navigation, the attributes llms-pages and llms-full-pages choose other ones.
class LlmsFiles
  LIST = "llms.txt"
  FULL = "llms-full.txt"

  # Removed from the pages which are read again: they do not change the text, and a diagram would be created a second time
  UNUSED_EXTENSIONS = %w[block block_macro inline_macro docinfo_processor postprocessor tree_processor]

  # source is the path of the page without its extension, nil for a link to another site
  Entry = Struct.new(:section, :text, :href, :source)

  def self.index?(document, site_root)
    site_root == "." && document.attr("docname") == "index" && document.attr?("docfile") && SiteNavigation.file?(document)
  end

  def self.list?(document)
    SiteNavigation.file?(document) && document.attr("llms-pages") != ""
  end

  def initialize(document)
    @document = document
    @attributes = SiteNavigation.build_attributes document
    @sources = File.dirname document.attr("docfile")
    @navigation = SiteNavigation.new(document, ".", document.attr("site-nav")).entries.flat_map do |entry|
      next [Entry.new("Pages", plain(entry.text), entry.href, entry.source)] if entry.is_a? SiteNavigation::Link
      entry.links.map { |link| Entry.new plain(entry.text), plain(link.text), link.href, link.source }
    end
    @default = @navigation.any? { |entry| entry.source == "index" } ? @navigation : [page_entry("index"), *@navigation]
    @pages = {}
  end

  def write(folder)
    listed = select "llms-pages"
    full = select("llms-full-pages").select { |entry| page? entry }.uniq(&:source)
    without_messages do
      write_file File.join(folder, FULL), full_text(full) unless full.empty?
      write_file File.join(folder, LIST), list_text(listed, !full.empty?) unless listed.empty?
    end
  end

  private

  def write_file(target, text)
    File.write target, text, mode: "w:UTF-8"
  end

  # The value is a list of names of the navigation and of paths of pages. It starts with the default if its first
  # name is excluded with "!", otherwise with nothing.
  def select(attribute)
    value = @document.attr attribute
    return @default if value.nil?
    names = value.split(",").map(&:strip).reject(&:empty?)
    names.reduce(names.first&.start_with?("!") ? @default : []) do |selected, name|
      found = find name.delete_prefix("!")
      raise ArgumentError, "#{attribute}: '#{name.delete_prefix "!"}' is neither in the navigation nor a page" if found.empty?
      name.start_with?("!") ? selected - found : selected | found
    end
  end

  def find(name)
    return @navigation.select { |entry| entry.section == name || entry.text == name } unless name.end_with? ".adoc"
    paths = Dir.glob(name, base: @sources).sort.reject { |path| File.basename(path).start_with? "_" }
    paths.flat_map do |path|
      source = path.delete_suffix ".adoc"
      entries = @navigation.select { |entry| entry.source == source }
      entries.empty? ? [page_entry(source)] : entries
    end
  end

  # A page which is not in the navigation
  def page_entry(source)
    Entry.new source == "index" ? "Pages" : "Other pages", nil, "#{source}#{@document.outfilesuffix}", source
  end

  def page?(entry)
    entry.source && File.file?(file(entry.source))
  end

  def list_text(entries, with_full)
    title = @document.attr("site-title", "")
    title = plain(@document.doctitle || "Documentation") if title.empty?
    link = "The text of the pages in one file, in AsciiDoc: [#{FULL}](#{FULL})" if with_full
    sections = entries.group_by(&:section).map { |name, links| "## #{name}\n\n#{links.map { |entry| item entry }.join "\n"}" }
    ["# #{title}", summary, link, *sections].compact.join("\n\n") + "\n"
  end

  def summary
    text = @document.attr("description") || @document.find_by(context: :paragraph).first&.content
    "> #{plain text}" unless text.nil? || text.empty?
  end

  def item(entry)
    page = page(entry.source) if page? entry
    text = entry.text || plain(page.doctitle || entry.source)
    description = page&.attr "description"
    "- [#{text.gsub(/[\[\]]/) { |char| "\\#{char}" }}](#{entry.href})#{": #{plain description}" if description}"
  end

  def full_text(entries)
    entries.map do |entry|
      text = page(entry.source).source.strip
      "// Page: #{entry.source}#{@document.outfilesuffix}\n#{used_attributes text}#{text}\n"
    end.join("\n")
  end

  # The attributes of the build are not in the text
  def used_attributes(text)
    names = text.scan(/(?<!\\)\{([\w-]+)\}/).flatten.uniq
    @attributes.map { |name, value| [name.to_s, value.to_s.delete_suffix("@")] }
        .select { |name, _| names.include? name }.sort.map { |name, value| ":#{name}: #{value}".rstrip + "\n" }.join
  end

  def page(source)
    @pages[source] ||= reduce source
  end

  # The includes are relative to the page, or to the base folder of the build if there is one
  def reduce(source)
    folders = [File.dirname(file(source)), @document.base_dir].uniq
    pages = folders.lazy.map { |folder| reduce_in folder, source }
    pages.find { |page| !page.source.include? "Unresolved directive in " } || pages.first
  end

  def reduce_in(folder, source)
    registry = Asciidoctor::Extensions.create(:llms) do
      UNUSED_EXTENSIONS.each { |kind| instance_variable_set "@#{kind}_extensions", nil }
    end
    Asciidoctor::Reducer.reduce_file file(source), safe: @document.safe, backend: "html5", base_dir: folder,
        attributes: @attributes.dup, extension_registry: registry
  end

  # They are already in the messages of the page
  def without_messages
    logger = Asciidoctor::LoggerManager.logger
    Asciidoctor::LoggerManager.logger = Asciidoctor::NullLogger.new
    yield
  ensure
    Asciidoctor::LoggerManager.logger = logger
  end

  def file(source)
    File.join @sources, "#{source}.adoc"
  end

  def plain(html)
    text = html.gsub(/<[^>]*>/, "").gsub(/\s+/, " ").strip
    text = text.gsub(/&#(\d+);/) { [$1.to_i].pack "U" }
    text.gsub("&lt;", "<").gsub("&gt;", ">").gsub("&amp;", "&").delete("\u200b")
  end
end
