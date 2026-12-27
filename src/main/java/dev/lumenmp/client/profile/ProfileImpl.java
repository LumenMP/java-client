package dev.lumenmp.client.profile;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

final class ProfileImpl implements Profile {

    private UUID id;

    private String name;
    private String discordId;

    private int hostingTickets;
    private int coins;

    private Locale locale;

    private Instant createdAt;
    private Instant lastLogin;

    private List<NameEntry> nameHistory = List.of();

    ProfileImpl() {}

    ProfileImpl(final Profile profile) {
        this.id = profile.id();
        this.name = profile.name();
        this.discordId = profile.discordId().orElse(null);
        this.hostingTickets = profile.hostingTickets();
        this.coins = profile.coins();
        this.locale = profile.locale();
        this.createdAt = profile.createdAt();
        this.lastLogin = profile.lastLogin().orElse(null);
        this.nameHistory = profile.nameHistory();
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
    public Optional<String> discordId() {
        return Optional.ofNullable(this.discordId);
    }

    @Override
    public void discordId(final String discordId) {
        this.discordId = discordId;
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
    public Locale locale() {
        return this.locale;
    }

    @Override
    public void locale(final Locale locale) {
        this.locale = locale;
    }

    @Override
    public Instant createdAt() {
        return this.createdAt;
    }

    @Override
    public Optional<Instant> lastLogin() {
        return Optional.ofNullable(this.lastLogin);
    }

    @Override
    public List<NameEntry> nameHistory() {
        return List.copyOf(this.nameHistory);
    }
}
