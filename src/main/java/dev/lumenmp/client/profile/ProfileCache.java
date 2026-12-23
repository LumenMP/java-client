package dev.lumenmp.client.profile;

import dev.lumenmp.common.cache.Cache;
import dev.lumenmp.common.identifier.Identifiable;

import java.time.Duration;
import java.util.Locale;
import java.util.UUID;

final class ProfileCache {

    private final Cache<UUID, Profile> profiles;
    private final Cache<String, NameEntry> names;

    ProfileCache(final Duration duration) {
        this.profiles = new Cache<>(duration);
        this.names = new Cache<>(duration);
    }

    void insert(final Profile profile) {
        this.profiles.purge();
        this.names.purge();

        this.profiles.insert(new ProfileImpl(profile));
        this.names.insert(new NameEntry(key(profile.name()), profile.id()));
    }

    void remove(final UUID id) {
        this.profiles.remove(id);
    }

    Profile find(final UUID id) {
        final Profile profile = this.profiles.find(id);
        return profile == null ? null : new ProfileImpl(profile);
    }

    Profile find(final String name) {
        final NameEntry entry = this.names.find(key(name));
        if (entry == null) {
            return null;
        }

        final Profile profile = this.find(entry.profileId());
        return profile != null && key(profile.name()).equals(entry.id()) ? profile : null;
    }

    private static String key(final String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    private record NameEntry(String id, UUID profileId) implements Identifiable<String> {}
}
