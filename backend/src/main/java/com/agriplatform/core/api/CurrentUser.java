package com.agriplatform.core.api;

import java.util.List;
import java.util.UUID;

/** The person making this request, and the company they are acting for (the X-Company-Id header). */
public interface CurrentUser {

    /** 401 when nobody is signed in. */
    UUID userId();

    String fullName();

    /** Empty for a worker or a platform admin, who belong to no company. */
    List<Membership> companies();

    /** 400 COMPANY_REQUIRED when the request names no company; 403 when the person does not belong to it. */
    UUID companyId();

    /** 403 when the person's role in the chosen company is below this one. */
    void require(Role atLeast);

    /** True for a platform admin (users.platform_admin). It is not a company role. */
    boolean platformAdmin();

    /** 403 FORBIDDEN unless the person is a platform admin. Use it only on read-only audit addresses. */
    void requirePlatformAdmin();

    record Membership(UUID companyId, String companyName, Role role) {}
}
