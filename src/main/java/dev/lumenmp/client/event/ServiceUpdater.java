package dev.lumenmp.client.event;

import dev.lumenmp.client.profile.ProfileServiceImpl;
import dev.lumenmp.client.rank.RankServiceImpl;
import dev.lumenmp.client.rank.type.RankTypeServiceImpl;
import dev.lumenmp.client.server.ServerServiceImpl;

import java.util.UUID;

public final class ServiceUpdater implements EventHandler {

    private final ProfileServiceImpl profiles;
    private final RankServiceImpl ranks;
    private final RankTypeServiceImpl rankTypes;
    private final ServerServiceImpl servers;

    public ServiceUpdater(
            final ProfileServiceImpl profiles,
            final RankServiceImpl ranks,
            final RankTypeServiceImpl rankTypes,
            final ServerServiceImpl servers) {
        this.profiles = profiles;
        this.ranks = ranks;
        this.rankTypes = rankTypes;
        this.servers = servers;
    }

    @Override
    public void onConnected() {
        this.profiles.invalidateAll();
        this.rankTypes.invalidateAll();
        this.ranks.synced(true);
        this.servers.invalidateAllPlayers();
        this.servers.notifyChange();
    }

    @Override
    public void onDisconnected() {
        this.ranks.synced(false);
    }

    @Override
    public void onEvent(final String type, final String subject) {
        switch (type) {
            case "profile.changed" -> this.profiles.invalidate(UUID.fromString(subject));
            case "ranks.changed" -> this.ranks.invalidate(UUID.fromString(subject));
            case "rank-type.changed" -> this.rankTypes.invalidate(subject);
            case "rank-type.deleted" -> {
                this.rankTypes.invalidate(subject);
                this.ranks.invalidateAll();
            }
            case "servers.changed" -> this.servers.notifyChange();
            case "server-players.changed" -> this.servers.notifyPlayersChange(subject);
            default -> {}
        }
    }
}
