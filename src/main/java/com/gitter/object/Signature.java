package com.gitter.object;

import java.time.ZoneOffset;
import java.util.Objects;

/**
 * Person + timestamp + timezone offset in Git author/committer line format.
 */
public record Signature(Person person, long epochSeconds, ZoneOffset offset) {

    public Signature {
        Objects.requireNonNull(person, "person");
        Objects.requireNonNull(offset, "offset");
    }

    /**
     * Formats as {@code Name <email> epoch +hhmm}.
     */
    public String toGitLine() {
        return person.name()
                + " <"
                + person.email()
                + "> "
                + epochSeconds
                + " "
                + formatGitOffset(offset);
    }

    /**
     * Git-style numeric offset {@code ±HHMM}.
     */
    public static String formatGitOffset(ZoneOffset offset) {
        int totalSeconds = offset.getTotalSeconds();
        char sign = totalSeconds >= 0 ? '+' : '-';
        int abs = Math.abs(totalSeconds);
        int hours = abs / 3600;
        int minutes = (abs % 3600) / 60;
        return String.format("%c%02d%02d", sign, hours, minutes);
    }
}
