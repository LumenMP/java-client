package dev.lumenmp.client.profile;

import java.util.Optional;
import java.util.UUID;

public interface ProfileService {

    Profile createRequest(final UUID id, final String name);

    Profile saveProfile(final Profile profile);

    Profile recordLogin(final UUID id);

    Optional<Profile> findProfileById(final UUID uniqueId);

    Optional<Profile> findProfileByName(final String name);

    Optional<Profile> findProfileByDiscordId(final String discordId);
}
