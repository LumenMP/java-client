package dev.lumenmp.client.profile;

import com.google.gson.annotations.JsonAdapter;
import dev.lumenmp.common.identifier.Identifiable;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@JsonAdapter(ProfileAdapter.class)
public interface Profile extends Identifiable<UUID> {

    @Override
    UUID id();

    String name();

    void name(final String name);

    Optional<String> discordId();

    void discordId(final String discordId);

    int hostingTickets();

    void hostingTickets(final int hostingTickets);

    int coins();

    void coins(final int coins);

    Locale locale();

    void locale(final Locale locale);

    Instant createdAt();

    Optional<Instant> lastLogin();

    List<NameEntry> nameHistory();
}
