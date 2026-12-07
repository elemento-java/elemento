import java.util.ArrayList;
import java.util.List;

import static elemental2.dom.DomGlobal.console;
import static org.jboss.elemento.intl.Collator.collator;
import static org.jboss.elemento.intl.CollatorOptions.collatorOptions;
import static org.jboss.elemento.intl.Sensitivity.base;

@SuppressWarnings("unused")
public class CollatorDemo {

    public void generalUsage() {
        // @start region = generalUsage
        console.log(collator("de").compare("ä", "z")); // a negative value: in German, ä sorts with a
        console.log(collator("sv").compare("ä", "z")); // a positive value: in Swedish, ä sorts after z

        var names = new ArrayList<>(List.of("Zoe", "Ärger", "Anna"));
        names.sort(collator("de").comparator());
        console.log(String.join(", ", names)); // "Anna, Ärger, Zoe"

        var baseCollator = collator("de", collatorOptions().sensitivity(base));
        console.log(baseCollator.compare("a", "ä")); // 0: base letters are equal
        console.log(baseCollator.compare("a", "A")); // 0: case is ignored
        // @end region = generalUsage
    }
}
