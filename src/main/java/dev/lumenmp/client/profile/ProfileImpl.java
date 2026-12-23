package dev.lumenmp.client.profile;

import java.time.Instant;
import java.util.UUID;

final class ProfileImpl implements Profile {

    private UUID id;

    private String name;

    private int hostingTickets;
    private int coins;

    private Instant createdAt;

    ProfileImpl() {}

    ProfileImpl(final Profile profile) {
        this.id = profile.id();
        this.name = profile.name();
        this.hostingTickets = profile.hostingTickets();
        this.coins = profile.coins();
        this.createdAt = profile.createdAt();
    }

    @Override
    public UUID id() {
        return this.id;
    }

    @Override
    public String name() {
        return this.name;
    }

    @Override
    public void name(final String name) {
        this.name = name;
    }

    @Override
    public int hostingTickets() {
        return this.hostingTickets;
    }

    @Override
    public void hostingTickets(final int hostingTickets) {
        this.hostingTickets = hostingTickets;
    }

    @Override
    public int coins() {
        return this.coins;
    }

    @Override
    public void coins(final int coins) {
        this.coins = coins;
    }

    @Override
    public Instant createdAt() {
        return this.createdAt;
    }
}
