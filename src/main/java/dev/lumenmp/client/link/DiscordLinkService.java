package dev.lumenmp.client.link;

import dev.lumenmp.client.profile.Profile;

import java.util.UUID;

public interface DiscordLinkService {

    DiscordLinkCode createLinkCode(final UUID profileId);

    Profile link(final String code, final String discordId);

    Profile unlink(final UUID profileId);
}
