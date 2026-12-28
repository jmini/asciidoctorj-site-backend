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

Gem::Specification.new do |s|
  s.name = "asciidoctorj-site-backend"
  s.version = "0.0.0"
  s.summary = "Asciidoctor backend for documentation sites"
  s.authors = ["Spring Team", "Jeremie Bresson"]
  s.add_runtime_dependency "asciidoctor-reducer"
  s.add_runtime_dependency "asciidoctor-tabs"
  s.files = ["lib/asciidoctorj-site-backend.rb"]
end
