package dev.lumenmp.client.profile;

import dev.lumenmp.client.call.Calls;
import retrofit2.Retrofit;

import java.time.Duration;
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
        return this.cached(Calls.executeRequired(this.api.createProfile(new ProfileCreationRequest(id, name))));
    }

    @Override
    public Profile saveProfile(final Profile profile) {
        this.cache.remove(profile.id());
        return this.cached(Calls.executeRequired(this.api.saveProfile(profile)));
    }

    @Override
    public Optional<Profile> findProfileById(final UUID uniqueId) {
        final Profile cached = this.cache.find(uniqueId);
        if (cached != null) {
            return Optional.of(cached);
        }
        return Optional.ofNullable(Calls.execute(this.api.findProfileById(uniqueId))).map(this::cached);
    }

    @Override
    public Optional<Profile> findProfileByName(final String name) {
        final Profile cached = this.cache.find(name);
        if (cached != null) {
            return Optional.of(cached);
        }
        return Optional.ofNullable(Calls.execute(this.api.findProfileByName(name))).map(this::cached);
    }

    private Profile cached(final Profile profile) {
        this.cache.insert(profile);
        return profile;
    }
}
