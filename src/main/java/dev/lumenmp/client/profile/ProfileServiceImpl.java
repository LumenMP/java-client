package dev.lumenmp.client.profile;

import dev.lumenmp.client.call.Calls;
import retrofit2.Retrofit;

import java.time.Duration;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public final class ProfileServiceImpl implements ProfileService {

    private final ProfileAPI api;
    private final ProfileCache cache;

    public ProfileServiceImpl(final Retrofit retrofit, final Duration cacheDuration) {
        this.api = retrofit.create(ProfileAPI.class);
        this.cache = new ProfileCache(cacheDuration);
    }

    @Override
    public Profile createRequest(final UUID id, final String name) {
        try {
            return Calls.executeRequired(this.api.createProfile(new ProfileCreationRequest(id, name)));
        } finally {
            this.cache.invalidate(id);
        }
    }

    @Override
    public Profile saveProfile(final Profile profile) {
        try {
            return Calls.executeRequired(this.api.saveProfile(profile));
        } finally {
            this.cache.invalidate(profile.id());
        }
    }

    @Override
    public Profile updateLocale(final UUID id, final Locale locale) {
        try {
            return Calls.executeRequired(this.api.updateLocale(id, new LocaleUpdateRequest(locale)));
        } finally {
            this.cache.invalidate(id);
        }
    }

    @Override
    public Profile recordLogin(final UUID id) {
        try {
            return Calls.executeRequired(this.api.recordLogin(id));
        } finally {
            this.cache.invalidate(id);
        }
    }

    @Override
    public Optional<Profile> findProfileById(final UUID uniqueId) {
        final Profile cached = this.cache.find(uniqueId);
        if (cached != null) {
            return Optional.of(cached);
        }

        final long version = this.cache.version();
        return this.cached(Calls.execute(this.api.findProfileById(uniqueId)), version);
    }

    @Override
    public Optional<Profile> findProfileByName(final String name) {
        final Profile cached = this.cache.find(name);
        if (cached != null) {
            return Optional.of(cached);
        }

        final long version = this.cache.version();
        return this.cached(Calls.execute(this.api.findProfileByName(name)), version);
    }

    @Override
    public Optional<Profile> findProfileByDiscordId(final String discordId) {
        final Profile cached = this.cache.findByDiscordId(discordId);
        if (cached != null) {
            return Optional.of(cached);
        }

        final long version = this.cache.version();
        return this.cached(Calls.execute(this.api.findProfileByDiscordId(discordId)), version);
    }

    public void invalidate(final UUID id) {
        this.cache.invalidate(id);
    }

    public void invalidateAll() {
        this.cache.clear();
    }

    private Optional<Profile> cached(final Profile profile, final long version) {
        if (profile != null) {
            this.cache.insert(profile, version);
        }
        return Optional.ofNullable(profile);
    }
}
