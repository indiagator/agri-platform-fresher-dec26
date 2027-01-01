/** The shapes of Integration's web addresses (docs/contracts.md, sections 2 and 6). */

/** One search result. `link` is a page in this app, for example /orders/orders/{id}. */
export interface Hit { type: string; id: string; title: string; subtitle: string | null; link: string }

export interface SearchAnswer { groups: { module: string; hits: Hit[] }[] }

/** One number on the home page. `value` arrives already formatted, for example "3" or "₹8,650.00". */
export interface Figure { label: string; value: string; link: string | null }

export interface Dashboard { groups: { module: string; figures: Figure[] }[] }
