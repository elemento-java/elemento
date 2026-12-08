# Elemento SafeHtml

Sets up [DOMPurify](https://github.com/cure53/DOMPurify) for [Elemento SafeHtml](https://elemento-java.github.io/safehtml.html) (`org.jboss.elemento:elemento-safehtml`), in GWT and J2CL applications.

`org.jboss.elemento.safehtml.Sanitizer` expects DOMPurify as global `DOMPurify`. This package installs it there.

## Installation

```
npm install @elemento-java/safehtml dompurify
```

`dompurify` is a peer dependency, so you choose the exact version and get its security fixes without waiting for an Elemento release.

## Usage

Import the package in your JavaScript entry point, before your GWT or J2CL application starts:

```js
import "@elemento-java/safehtml";
```

The default export is the DOMPurify instance, should you need it in JavaScript:

```js
import DOMPurify from "@elemento-java/safehtml";
```

If the global is missing, `Sanitizer.sanitize(...)` throws an `IllegalStateException` that names this package.

## License

Apache-2.0
