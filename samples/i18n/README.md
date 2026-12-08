# I18n Sample

Showcases and tests the modules `elemento-i18n` and `elemento-safehtml` in GWT and J2CL. See the [Message Bundles](https://elemento-java.github.io/i18n) guide for the concepts used here.

## Modules

| Module       | Description                                                                                                                         |
|--------------|-------------------------------------------------------------------------------------------------------------------------------------|
| `library`    | A stand-in for a third-party widget library with its own message bundle in the namespace `widgets`                                   |
| `library-de` | The German catalog artifact of the library (`META-INF/elemento-i18n/catalogs/de.json`)                                              |
| `common`     | The application: message bundles, the catalogs `de` and `de-AT` in `src/main/i18n`, and the code shared by both entry points         |
| `gwt`        | The GWT entry point. `merge-catalogs` merges the application and library catalogs into `catalogs/<locale>.json`                     |
| `j2cl`       | The J2CL entry point, built the same way                                                                                            |

`common` overrides one key of the library (`widgets.TableMessages.empty`) to show that application catalogs win over catalog artifacts.

## Build and run

```shell
# from the repository root
./mvnw install -P samples,prod
```

Then serve `samples/dist/target` with any static web server and open `/samples/i18n/gwt/` or `/samples/i18n/j2cl/`.

## URL parameters

| Parameter      | Description                                                                                                            |
|----------------|------------------------------------------------------------------------------------------------------------------------|
| `locale`       | The requested locale, e.g. `de`, `de-AT`, `de-CH` (falls back to `de`), `fr` (falls back to English) or malformed values |
| `fail`         | Simulates a failing catalog fetch: the application starts with the English texts and shows a banner                    |
| `test=hostile` | Installs translations containing markup and checks that none of it reaches the DOM as HTML                              |
| `noglobals`    | Removes the global `IntlMessageFormat` before startup to show the error message                                         |
