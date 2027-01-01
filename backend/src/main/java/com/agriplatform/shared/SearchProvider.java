package com.agriplatform.shared;

import java.util.List;
import java.util.UUID;

/**
 * Every module, Core included, has one Spring bean of this; Integration's search box asks them all (docs/contracts.md, section 2).
 */
public interface SearchProvider {

    /** The module's name, as in its web addresses: "core", "catalogue", "orders", ... */
    String module();

    /** Only what the signed-in person may open, best first, at most {@code limit} hits. Blank text answers nothing. */
    List<Hit> search(String text, int limit);

    /** @param link the page in the React app, for example /orders/orders/{id} */
    record Hit(String type, UUID id, String title, String subtitle, String link) {}
}
