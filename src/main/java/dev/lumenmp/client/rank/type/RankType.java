package dev.lumenmp.client.rank.type;

import dev.lumenmp.common.identifier.Identifiable;

public record RankType(
        String id,
        int weight,
        boolean unlimitedHostingTickets,
        boolean visible,
        boolean staff)
        implements Identifiable<String> {

    public String nameKey() {
        return "rank." + this.id + ".name";
    }

    public String displayKey() {
        return "rank." + this.id + ".display";
    }
}
