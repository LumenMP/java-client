package dev.lumenmp.client.link;

import dev.lumenmp.client.call.Calls;
import dev.lumenmp.client.profile.Profile;
import dev.lumenmp.client.profile.ProfileServiceImpl;
import retrofit2.Retrofit;

import java.util.UUID;

public final class DiscordLinkServiceImpl implements DiscordLinkService {

    private final DiscordLinkAPI api;
    private final ProfileServiceImpl profileService;

    public DiscordLinkServiceImpl(final Retrofit retrofit, final ProfileServiceImpl profileService) {
        this.api = retrofit.create(DiscordLinkAPI.class);
        this.profileService = profileService;
    }

    @Override
    public DiscordLinkCode createLinkCode(final UUID profileId) {
        return Calls.executeRequired(this.api.createLinkCode(profileId));
    }

    @Override
    public Profile link(final String code, final String discordId) {
        final Profile profile = Calls.executeRequired(this.api.link(new DiscordLinkRequest(code, discordId)));
        this.profileService.invalidate(profile.id());
        return profile;
    }

    @Override
    public Profile unlink(final UUID profileId) {
        try {
            return Calls.executeRequired(this.api.unlink(profileId));
        } finally {
            this.profileService.invalidate(profileId);
        }
    }
}
