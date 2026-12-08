# Elemento I18n

Sets up [intl-messageformat](https://formatjs.github.io/docs/intl-messageformat) and [DOMPurify](https://github.com/cure53/DOMPurify) for [Elemento I18n](https://elemento-java.github.io/i18n.html) (`org.jboss.elemento:elemento-i18n`), in GWT and J2CL applications.

`org.jboss.elemento.i18n.Catalog` expects intl-messageformat as global `IntlMessageFormat`, and rich-text messages need DOMPurify as global `DOMPurify`. This package installs both (DOMPurify through [`@elemento-java/safehtml`](https://www.npmjs.com/package/@elemento-java/safehtml)).

## Installation

```
npm install @elemento-java/i18n intl-messageformat dompurify
```

`intl-messageformat` and `dompurify` are peer dependencies, so you choose their exact versions.

## Usage

Import the package in your JavaScript entry point, before your GWT or J2CL application starts:

```js
import "@elemento-java/i18n";
```

If a global is missing, formatting fails with an `IllegalStateException` that names the package to import.

## License

Apache-2.0
