package dev.lumenmp.client.language;

import dev.lumenmp.common.identifier.Identifiable;

import java.util.Locale;

public record Language(String id, String headTexture) implements Identifiable<String> {

    public Locale locale() {
        return Locale.forLanguageTag(this.id);
    }
}
