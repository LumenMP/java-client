package dev.lumenmp.client.profile;

import dev.lumenmp.client.cache.InvalidatingCache;
import dev.lumenmp.common.identifier.Identifiable;

import java.time.Duration;
import java.util.Locale;
import java.util.UUID;

final class ProfileCache {

    private final InvalidatingCache<UUID, Profile> profiles;
    private final InvalidatingCache<String, NameEntry> names;

    ProfileCache(final Duration duration) {
        this.profiles = new InvalidatingCache<>(duration);
        this.names = new InvalidatingCache<>(duration);
    }

    long version() {
        return this.profiles.version();
    }

    void insert(final Profile profile, final long fetchedVersion) {
        this.profiles.insert(new ProfileImpl(profile), fetchedVersion);
        this.names.insert(new NameEntry(key(profile.name()), profile.id()), this.names.version());
    }

    void invalidate(final UUID id) {
        this.profiles.invalidate(id);
    }

    void clear() {
        this.profiles.clear();
        this.names.clear();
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
