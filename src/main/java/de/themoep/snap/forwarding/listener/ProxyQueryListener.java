package de.themoep.snap.forwarding.listener;

/*
 * Snap
 * Copyright (c) 2021 Max Lee aka Phoenix616 (max@themoep.de)
 *
 * This program is free software: you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation, either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public
 * License along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.proxy.server.QueryResponse;
import de.themoep.snap.Snap;
import io.github.waterfallmc.waterfall.QueryResult;
import io.github.waterfallmc.waterfall.event.ProxyQueryEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Velocity 4.x rewrote the query API: ProxyQueryEvent now carries
 * (QueryType, InetAddress, QueryResponse) where QueryResponse is immutable.
 * We rebuild it via toBuilder() after letting Bungee/Waterfall plugins mutate
 * the embedded QueryResult.
 *
 * <p>The legacy code was correct except for the type name: it used
 * {@code net.md_5.bungee.api.event.QueryResponse} which does not exist in
 * waterfall-api; the real type is {@link QueryResult}.</p>
 */
public class ProxyQueryListener extends ForwardingListener {

    public ProxyQueryListener(Snap snap) {
        super(snap, ProxyQueryEvent.class);
    }

    @Subscribe
    public void on(com.velocitypowered.api.event.query.ProxyQueryEvent event) {
        QueryResponse velocityResponse = event.getResponse();

        // QueryResult only exposes a 10-arg constructor (no no-arg, no setPlayers
        // since players is final). Build a fully-populated input, let Bungee/
        // Waterfall plugins mutate the output, then rebuild a Velocity
        // QueryResponse from the mutated result.
        QueryResult bungeeInput = new QueryResult(
                velocityResponse.getHostname(),
                "SMP",
                velocityResponse.getMap(),
                velocityResponse.getCurrentPlayers(),
                velocityResponse.getMaxPlayers(),
                velocityResponse.getProxyPort(),
                velocityResponse.getProxyHost(),
                "",
                new ArrayList<>(velocityResponse.getPlayers()),
                velocityResponse.getGameVersion()
        );

        QueryResult bungeeOutput = snap.getBungeeAdapter()
                .getPluginManager()
                .callEvent(new ProxyQueryEvent(
                        snap.getBungeeAdapter().getProxy().getListener(),
                        bungeeInput
                ))
                .getResult();

        List<String> players = bungeeOutput.getPlayers() == null
                ? new ArrayList<>()
                : bungeeOutput.getPlayers();

        QueryResponse updated = velocityResponse.toBuilder()
                .hostname(bungeeOutput.getMotd())
                .map(bungeeOutput.getWorldName())
                .currentPlayers(bungeeOutput.getOnlinePlayers())
                .maxPlayers(bungeeOutput.getMaxPlayers())
                .proxyPort(bungeeOutput.getPort())
                .proxyHost(bungeeOutput.getAddress())
                .players(players)
                .gameVersion(bungeeOutput.getVersion())
                .build();

        event.setResponse(updated);
    }
}
