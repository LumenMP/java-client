package dev.lumenmp.client.profile;

import dev.lumenmp.client.cache.InvalidatingCache;
import dev.lumenmp.common.identifier.Identifiable;

import java.time.Duration;
import java.util.Locale;
import java.util.UUID;

final class ProfileCache {

    private final InvalidatingCache<UUID, Profile> profiles;
    private final InvalidatingCache<String, NameKeyEntry> names;
    private final InvalidatingCache<String, DiscordEntry> discordIds;

    ProfileCache(final Duration duration) {
        this.profiles = new InvalidatingCache<>(duration);
        this.names = new InvalidatingCache<>(duration);
        this.discordIds = new InvalidatingCache<>(duration);
    }

    private static String key(final String name) {
        return name.toLowerCase(Locale.ROOT);
    }

    long version() {
        return this.profiles.version();
    }

    void insert(final Profile profile, final long fetchedVersion) {
        this.profiles.insert(new ProfileImpl(profile), fetchedVersion);
        this.names.insert(new NameKeyEntry(key(profile.name()), profile.id()), this.names.version());
        profile.discordId()
                .ifPresent(discordId ->
                        this.discordIds.insert(new DiscordEntry(discordId, profile.id()), this.discordIds.version()));
    }

    void invalidate(final UUID id) {
        this.profiles.invalidate(id);
    }

    void clear() {
        this.profiles.clear();
        this.names.clear();
        this.discordIds.clear();
    }

    Profile find(final UUID id) {
        final Profile profile = this.profiles.find(id);
        return profile == null ? null : new ProfileImpl(profile);
    }

    Profile find(final String name) {
        final NameKeyEntry entry = this.names.find(key(name));
        if (entry == null) {
            return null;
        }

        final Profile profile = this.find(entry.profileId());
        return profile != null && key(profile.name()).equals(entry.id()) ? profile : null;
    }

    Profile findByDiscordId(final String discordId) {
        final DiscordEntry entry = this.discordIds.find(discordId);
        if (entry == null) {
            return null;
        }

        final Profile profile = this.find(entry.profileId());
        return profile != null && profile.discordId().filter(discordId::equals).isPresent() ? profile : null;
    }

    private record NameKeyEntry(String id, UUID profileId) implements Identifiable<String> {}

    private record DiscordEntry(String id, UUID profileId) implements Identifiable<String> {}
}
