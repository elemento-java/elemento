// noinspection BadExpressionStatementJS,JSUnusedGlobalSymbols,SpellCheckingInspection,ES6ConvertVarToLetConst,JSCommentMatchesSignature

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

/**
 * @fileoverview Externs for DOMPurify (https://github.com/cure53/DOMPurify), used by elemento-safehtml.
 * @externs
 */

/** @const */
var DOMPurify = {};

/**
 * @param {string} dirty
 * @param {!DOMPurifyConfig=} config
 * @return {string}
 */
DOMPurify.sanitize = function (dirty, config) {};

/**
 * Configuration options for DOMPurify.sanitize().
 * @record
 */
function DOMPurifyConfig() {}

/** @type {!Array<string>|undefined} */
DOMPurifyConfig.prototype.ALLOWED_TAGS;

/** @type {!Array<string>|undefined} */
DOMPurifyConfig.prototype.ALLOWED_ATTR;

/** @type {!Array<string>|undefined} */
DOMPurifyConfig.prototype.FORBID_TAGS;

/** @type {!Array<string>|undefined} */
DOMPurifyConfig.prototype.FORBID_ATTR;

/** @type {boolean|undefined} */
DOMPurifyConfig.prototype.ALLOW_DATA_ATTR;

/** @type {boolean|undefined} */
DOMPurifyConfig.prototype.ALLOW_ARIA_ATTR;

/** @type {!RegExp|undefined} */
DOMPurifyConfig.prototype.ALLOWED_URI_REGEXP;

/** @type {boolean|undefined} */
DOMPurifyConfig.prototype.ALLOW_UNKNOWN_PROTOCOLS;

/** @type {boolean|undefined} */
DOMPurifyConfig.prototype.KEEP_CONTENT;
