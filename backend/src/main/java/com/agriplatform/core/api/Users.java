package com.agriplatform.core.api;

import java.util.Optional;
import java.util.UUID;

/** A person's name, for example a worker's on a job. Email and password never leave Core. */
public interface Users {

    Optional<UserView> find(UUID userId);

    record UserView(UUID id, String fullName) {}
}
