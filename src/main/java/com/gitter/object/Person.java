package com.gitter.object;

import java.util.Objects;

/**
 * Author identity (name + email) for commit metadata.
 */
public record Person(String name, String email) {

    public Person {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(email, "email");
    }
}
