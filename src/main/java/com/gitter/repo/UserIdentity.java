package com.gitter.repo;

import com.gitter.object.Person;
import com.gitter.object.Signature;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * Author/committer identity from {@code gitter.user.*} / env / defaults (research.md).
 */
public final class UserIdentity {

    private UserIdentity() {
    }

    public static Person person() {
        String name = firstNonBlank(
                System.getProperty("gitter.user.name"),
                System.getenv("GITTER_USER_NAME"),
                "gitter");
        String email = firstNonBlank(
                System.getProperty("gitter.user.email"),
                System.getenv("GITTER_USER_EMAIL"),
                "gitter@localhost");
        return new Person(name, email);
    }

    public static Signature signatureNow() {
        Person p = person();
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.now(), ZoneId.systemDefault());
        return new Signature(p, zdt.toEpochSecond(), zdt.getOffset());
    }

    private static String firstNonBlank(String a, String b, String fallback) {
        if (a != null && !a.isBlank()) {
            return a.trim();
        }
        if (b != null && !b.isBlank()) {
            return b.trim();
        }
        return Objects.requireNonNull(fallback);
    }
}
