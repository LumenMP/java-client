package dev.lumenmp.client.server;

import java.util.Set;
import java.util.UUID;

record GameServerHeartbeatRequest(String type, String host, int port, Set<UUID> players) {}
