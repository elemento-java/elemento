/*
 *  Copyright 2023 Red Hat
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
import groovy.json.JsonSlurper

def i18n = new File(basedir, 'target/i18n')
def german = new JsonSlurper().parse(new File(i18n, 'de.json'))
assert german == ['app.AppMessages.items': '{count, plural, one {# Server} other {# Server}}',
                  'app.AppMessages.title': 'Server', 'lib.LibMessages.empty': 'Keine Ergebnisse',
                  'lib.LibMessages.save': 'Ablegen'] // flat: the ARB metadata is not merged

def austrian = new JsonSlurper().parse(new File(i18n, 'de-AT.json'))
assert austrian == ['app.AppMessages.title': 'Server (AT)']
assert !new File(i18n, 'de.arb').exists() && !new File(i18n, 'de-AT.arb').exists()

def log = new File(basedir, 'build.log').text
assert log.contains("src/main/i18n/de.arb overrides 'lib.LibMessages.save' of ")
assert log.contains('Translation catalogs in ')
