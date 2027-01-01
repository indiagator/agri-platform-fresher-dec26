/**
 * Payments and invoices, with sample payments only. Owner: Group 8.
 *
 * <p>Everything here is private to this module except the {@code api} package. {@code allowedDependencies} is the agreed list
 * in docs/shared-data-model.md, section 7; a build test fails when code goes beyond it. {@code logistics::api} is there only to
 * hear {@code ShipmentCharged} (docs/contracts.md, section 3.8).
 */
@org.springframework.modulith.ApplicationModule(allowedDependencies = {"shared", "core::api", "orders::api", "logistics::api"})
package com.agriplatform.billing;
