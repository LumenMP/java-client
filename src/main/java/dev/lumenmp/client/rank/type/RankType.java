package dev.lumenmp.client.rank.type;

import dev.lumenmp.common.identifier.Identifiable;

public record RankType(
        String id,
        String name,
        String display,
        int weight,
        boolean unlimitedHostingTickets,
        boolean visible,
        boolean staff)
        implements Identifiable<String> {}
