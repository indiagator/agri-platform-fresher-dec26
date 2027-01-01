package com.agriplatform.shared;

import java.util.List;

/**
 * Every module, Core included, has one Spring bean of this; Integration's dashboard shows the figures (docs/contracts.md, section 2).
 */
public interface SummaryProvider {

    /** The module's name, as in its web addresses. */
    String module();

    /** Up to three numbers that matter to the signed-in person and the chosen company. Empty when no company is chosen. */
    List<Figure> summary();

    /** @param value already formatted, for example "3" or "₹8,650.00" */
    record Figure(String label, String value, String link) {}
}
