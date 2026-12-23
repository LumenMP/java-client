package dev.lumenmp.client.server;

record GameServerHeartbeatRequest(String type, String host, int port) {}
