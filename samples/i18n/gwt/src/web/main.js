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
// Sets up the globals IntlMessageFormat and DOMPurify, which elemento-i18n expects.
import "@elemento-java/i18n";
import "./styles.css";

// Test mode: simulate an application that forgot to import @elemento-java/i18n.
if (new URLSearchParams(location.search).has("noglobals")) {
    delete globalThis.IntlMessageFormat;
}

// Start the application only now. A module script like this one runs after classic scripts, so a
// <script src="i18n.nocache.js"> in index.html would start the application before the globals exist.
const app = document.createElement("script");
app.src = "i18n.nocache.js";
document.head.append(app);
