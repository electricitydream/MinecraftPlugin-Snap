package de.themoep.snap;

/*
 * Snap
 * Copyright (c) 2020 Max Lee aka Phoenix616 (max@themoep.de)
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

import com.google.gson.JsonElement;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.LegacyChannelIdentifier;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import com.velocitypowered.api.proxy.server.ServerPing.Players;
import com.velocitypowered.api.proxy.server.ServerPing.SamplePlayer;
import com.velocitypowered.api.proxy.server.ServerPing.Version;
import com.velocitypowered.api.util.ModInfo;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.md_5.bungee.api.Favicon;
import net.md_5.bungee.api.ServerPing;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.api.scheduler.ScheduledTask;
import net.md_5.bungee.chat.ComponentSerializer;

import java.util.Arrays;
import java.util.stream.Collectors;

public class SnapUtils {

    public static ChannelIdentifier createChannelIdentifier(String channel) {
        if (channel.contains(":")) {
            String[] split = channel.split(":", 2);
            return MinecraftChannelIdentifier.create(split[0], split[1]);
        }
        return new LegacyChannelIdentifier(channel);
    }

    public static <T extends Enum, S extends Enum> T convertEnum(S source, T def) {
        try {
            return (T) Enum.valueOf(def.getClass(), source.name());
        } catch (IllegalArgumentException e) {
            return def;
        }
    }

    /**
     * Bridge between Bungee {@link BaseComponent} and Adventure {@link Component}.
     *
     * <p>Adventure 5.x removed {@code BungeeComponentSerializer} which the old
     * code relied on. The replacement is to bounce through Mojang's JSON chat
     * format: GsonComponentSerializer (Adventure) ↔ {@link ComponentSerializer}
     * (Bungee's Mojang-format serializer). This preserves colour, hover and
     * click events instead of dropping them to plain text.</p>
     */
    public static BaseComponent[] convertComponent(Component component) {
        if (component == null) {
            return new ComponentBuilder().create();
        }
        JsonElement tree = GsonComponentSerializer.gson().serializeToTree(component);
        return new BaseComponent[]{ComponentSerializer.deserialize(tree)};
    }

    public static Component convertComponent(BaseComponent... components) {
        if (components == null || components.length == 0) {
            return Component.empty();
        }
        // BaseComponent[] has no public constructor on ComponentBuilder, so build
        // an empty one and append each part. The resulting BaseComponent carries
        // them as extras, which serializes back to the same JSON shape.
        ComponentBuilder builder = new ComponentBuilder();
        for (BaseComponent part : components) {
            builder.append(part);
        }
        JsonElement tree = ComponentSerializer.toJson(builder.build());
        return GsonComponentSerializer.gson().deserializeFromTree(tree);
    }

    public static ServerPing convertPing(com.velocitypowered.api.proxy.server.ServerPing vPing) {
        BaseComponent motd = new net.md_5.bungee.api.chat.TextComponent();
        motd.setExtra(Arrays.asList(convertComponent(vPing.getDescriptionComponent())));
        ServerPing bPing = new ServerPing(
                new ServerPing.Protocol(vPing.getVersion().getName(), vPing.getVersion().getProtocol()),
                vPing.getPlayers().map(p -> new ServerPing.Players(
                        p.getMax(),
                        p.getOnline(),
                        p.getSample().stream()
                                .map(s -> new ServerPing.PlayerInfo(s.getName(), s.getId()))
                                .toArray(ServerPing.PlayerInfo[]::new)
                )).orElse(null),
                motd,
                vPing.getFavicon().map(f -> Favicon.create(f.getBase64Url())).orElse(null)
        );
        if (vPing.getModinfo().isPresent()) {
            bPing.getModinfo().setType(vPing.getModinfo().get().getType());
            bPing.getModinfo().setModList(vPing.getModinfo().get().getMods().stream()
                    .map(m -> new ServerPing.ModItem(m.getId(), m.getVersion()))
                    .collect(Collectors.toList()));
        }

        return bPing;
    }

    public static com.velocitypowered.api.proxy.server.ServerPing convertPing(ServerPing ping) {
        return new com.velocitypowered.api.proxy.server.ServerPing(
                new Version(ping.getVersion().getProtocol(), ping.getVersion().getName()),
                ping.getPlayers() != null ? new Players(
                        ping.getPlayers().getOnline(),
                        ping.getPlayers().getMax(),
                        Arrays.stream(ping.getPlayers().getSample())
                                .map(p -> new com.velocitypowered.api.proxy.server.ServerPing.SamplePlayer(p.getName(), p.getUniqueId()))
                                .collect(Collectors.toList())
                ) : null,
                convertComponent(ping.getDescriptionComponent()),
                ping.getFaviconObject() != null ? new com.velocitypowered.api.util.Favicon(ping.getFaviconObject().getEncoded()) : null,
                new ModInfo(ping.getModinfo().getType(), ping.getModinfo().getModList().stream()
                        .map(m -> new ModInfo.Mod(m.getModid(), m.getVersion()))
                        .collect(Collectors.toList()))
        );
    }

    public static ScheduledTask convertTask(Plugin plugin, Runnable runnable, com.velocitypowered.api.scheduler.ScheduledTask vTask) {
        return new ScheduledTask() {
            @Override
            public int getId() {
                // Velocity 4 removed ScheduledTask.getId(); use a stable hash
                return System.identityHashCode(vTask);
            }

            @Override
            public Plugin getOwner() {
                return plugin;
            }

            @Override
            public Runnable getTask() {
                return runnable;
            }

            @Override
            public void cancel() {
                vTask.cancel();
            }
        };
    }
}
