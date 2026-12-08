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
def english = new JsonSlurper().parse(new File(i18n, 'en.json'))
assert english == ['app.AppMessages.items': '{count, plural, one {# server} other {# servers}}',
                   'app.AppMessages.title': 'Servers', 'lib.LibMessages.empty': 'No results', 'lib.LibMessages.save': 'Save']

def german = new JsonSlurper().parse(new File(i18n, 'de.json'))
assert german['lib.LibMessages.save'] == 'Ablegen'           // the app overrides the library's catalog
assert german['lib.LibMessages.empty'] == 'Keine Ergebnisse' // from the library's catalog
assert german['app.AppMessages.title'] == 'Server'
assert new File(i18n, 'de.json').text.startsWith('{\n  "app.AppMessages.items"') // sorted

def log = new File(basedir, 'build.log').text
assert log.contains("overrides 'lib.LibMessages.save' of ")
assert log.contains('Translation catalogs in ')

def arb = new JsonSlurper().parse(new File(i18n, 'en.arb'))
assert arb['@@locale'] == 'en'
assert arb['app.AppMessages.items'] == english['app.AppMessages.items']
assert arb['@app.AppMessages.items'] == [description: 'Description of app.AppMessages.items', placeholders: [count: [:]]]
assert arb['@app.AppMessages.title'] == [description: 'Description of app.AppMessages.title'] // no placeholders
assert arb.keySet().findAll { !it.startsWith('@') } == english.keySet() // the same messages as en.json
assert new File(i18n, 'en.arb').text.startsWith('{\n  "@@locale": "en",\n  "app.AppMessages.items"') // sorted

def pseudo = new JsonSlurper().parse(new File(i18n, 'en-XA.json'), 'UTF-8')
assert pseudo == ['app.AppMessages.items': '[{count, plural, one {# šéŕṽéŕ ~~~} other {# šéŕṽéŕš ~~~}}]',
                  'app.AppMessages.title': '[Šéŕṽéŕš ~~~]', 'lib.LibMessages.empty': '[Ñö ŕéšûļţš ~~~]',
                  'lib.LibMessages.save': '[Šåṽé ~~]']
