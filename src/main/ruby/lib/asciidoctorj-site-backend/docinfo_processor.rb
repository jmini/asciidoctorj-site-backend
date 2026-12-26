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

class SiteDocinfoProcessor < Asciidoctor::Extensions::DocinfoProcessor
  def process(document)
    return unless document.backend == "jmini-html"
    setup, site = %w[js/setup.js js/site.js].map {|file| SiteHtml5Converter.site_path document, file }
    %(<script src="#{setup}"></script><script defer src="#{site}"></script>)
  end
end

Asciidoctor::Extensions.register do
  docinfo_processor SiteDocinfoProcessor
end
