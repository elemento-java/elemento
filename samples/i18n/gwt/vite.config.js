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
import { defineConfig, lazyPlugins } from "vite-plus";
import { resolve } from "path";
import { existsSync, createReadStream } from "fs";

const outDir = resolve(import.meta.dirname, "target/i18n-sample");
const serveDirs = [outDir];

// Serves the compiled application and the merged catalogs during development
function serveApplication() {
    return {
        name: "serve-application",
        configureServer(server) {
            server.middlewares.use((req, res, next) => {
                const path = req.url.split("?")[0].replace(/^\/samples\/i18n\/gwt\//, "");
                if (path.match(/\.nocache\.js$|\.cache\.js$|compilation-mappings\.txt$|^catalogs\/.*\.json$/)) {
                    for (const dir of serveDirs) {
                        const filePath = resolve(dir, path);
                        if (existsSync(filePath)) {
                            res.setHeader(
                                "Content-Type",
                                path.endsWith(".json") ? "application/json" : "application/javascript",
                            );
                            createReadStream(filePath).pipe(res);
                            return;
                        }
                    }
                }
                next();
            });
        },
    };
}

export default defineConfig({
    fmt: {},
    lint: {
        jsPlugins: [{ name: "vite-plus", specifier: "vite-plus/oxlint-plugin" }],
        rules: { "vite-plus/prefer-vite-plus-imports": "error" },
        options: { typeAware: true, typeCheck: true },
    },
    root: "src/web",
    base: "/samples/i18n/gwt/",
    plugins: lazyPlugins(() => [serveApplication()]),
    build: {
        outDir,
        emptyOutDir: false,
    },
});
