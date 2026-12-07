import static elemental2.dom.DomGlobal.console;
import static org.jboss.elemento.intl.PluralRules.pluralRules;
import static org.jboss.elemento.intl.PluralRulesOptions.pluralRulesOptions;
import static org.jboss.elemento.intl.PluralType.ordinal;

@SuppressWarnings("unused")
public class PluralRulesDemo {

    public void generalUsage() {
        // @start region = generalUsage
        var enRules = pluralRules("en-US");
        console.log(enRules.select(0)); // "other"
        console.log(enRules.select(1)); // "one"
        console.log(enRules.select(2)); // "other"

        var plRules = pluralRules("pl");
        console.log(plRules.select(1)); // "one"
        console.log(plRules.select(3)); // "few"
        console.log(plRules.select(5)); // "many"
        console.log(plRules.selectCategory(3)); // PluralCategory.few

        var ordinalRules = pluralRules("en-US", pluralRulesOptions().type(ordinal));
        console.log(ordinalRules.select(1)); // "one" -> 1st
        console.log(ordinalRules.select(2)); // "two" -> 2nd
        console.log(ordinalRules.select(3)); // "few" -> 3rd
        console.log(ordinalRules.select(4)); // "other" -> 4th
        // @end region = generalUsage
    }
}
