package net.md_5.bungee;

/*
 * Snap - BungeeCord main-class shim
 * Copyright (c) 2024 MengNiang (Adapted from Snap by Phoenix616)
 *
 * Licensed under the LGPLv3, same terms as the rest of Snap.
 *
 * Real BungeeCord plugins sometimes reach past the API and call
 * {@code BungeeCord.getInstance()} to grab the main server object. The
 * upstream BungeeCord class is the BungeeCord server's bootstrap class, not
 * part of the plugin API, so by default a classloader that lives inside
 * Velocity cannot resolve {@code net.md_5.bungee.BungeeCord} and the plugin
 * dies with NoClassDefFoundError.
 *
 * This shim extends {@link net.md_5.bungee.api.ProxyServer} (the same
 * parent real BungeeCord extends) and forwards every public method to the
 * existing {@link de.themoep.snap.forwarding.SnapProxyServer} singleton. That
 * way {@code BungeeCord.getInstance().getPlayers()} etc. behave identically
 * to {@code ProxyServer.getInstance().getPlayers()}.
 *
 * <p>The single instance is created lazily on the first call to
 * {@link #getInstance()} and is bound to the same object the rest of Snap
 * already uses internally.</p>
 */

import de.themoep.snap.forwarding.SnapProxyServer;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.Favicon;
import net.md_5.bungee.api.ProxyConfig;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.ReconnectHandler;
import net.md_5.bungee.api.Title;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.config.ConfigurationAdapter;
import net.md_5.bungee.api.config.ListenerInfo;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.PluginManager;
import net.md_5.bungee.api.scheduler.TaskScheduler;

import java.io.File;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

public final class BungeeCord extends ProxyServer {

    private static BungeeCord instance;

    public static BungeeCord getInstance() {
        if (instance == null) {
            instance = new BungeeCord();
        }
        return instance;
    }

    private final ProxyServer snapProxy = SnapProxyServer.getInstance();

    @Override
    public String getName() {
        return snapProxy.getName();
    }

    @Override
    public String getVersion() {
        return snapProxy.getVersion();
    }

    @Override
    public String getTranslation(String name, Object... args) {
        return snapProxy.getTranslation(name, args);
    }

    @Override
    public Logger getLogger() {
        return snapProxy.getLogger();
    }

    @Override
    public Collection<ProxiedPlayer> getPlayers() {
        return snapProxy.getPlayers();
    }

    @Override
    public ProxiedPlayer getPlayer(String name) {
        return snapProxy.getPlayer(name);
    }

    @Override
    public ProxiedPlayer getPlayer(UUID uuid) {
        return snapProxy.getPlayer(uuid);
    }

    @Override
    public Map<String, ServerInfo> getServers() {
        return snapProxy.getServers();
    }

    @Override
    public Map<String, ServerInfo> getServersCopy() {
        return snapProxy.getServersCopy();
    }

    @Override
    public ServerInfo getServerInfo(String name) {
        return snapProxy.getServerInfo(name);
    }

    @Override
    public PluginManager getPluginManager() {
        return snapProxy.getPluginManager();
    }

    @Override
    public ConfigurationAdapter getConfigurationAdapter() {
        return snapProxy.getConfigurationAdapter();
    }

    @Override
    public void setConfigurationAdapter(ConfigurationAdapter adapter) {
        snapProxy.setConfigurationAdapter(adapter);
    }

    @Override
    public ReconnectHandler getReconnectHandler() {
        return snapProxy.getReconnectHandler();
    }

    @Override
    public void setReconnectHandler(ReconnectHandler handler) {
        snapProxy.setReconnectHandler(handler);
    }

    @Override
    public void stop() {
        snapProxy.stop();
    }

    @Override
    public void stop(String reason) {
        snapProxy.stop(reason);
    }

    @Override
    public void registerChannel(String channel) {
        snapProxy.registerChannel(channel);
    }

    @Override
    public void unregisterChannel(String channel) {
        snapProxy.unregisterChannel(channel);
    }

    @Override
    public Collection<String> getChannels() {
        return snapProxy.getChannels();
    }

    @Override
    public String getGameVersion() {
        return snapProxy.getGameVersion();
    }

    @Override
    public int getProtocolVersion() {
        return snapProxy.getProtocolVersion();
    }

    @Override
    public ServerInfo constructServerInfo(String name, InetSocketAddress address, String motd, boolean restricted) {
        return snapProxy.constructServerInfo(name, address, motd, restricted);
    }

    @Override
    public ServerInfo constructServerInfo(String name, SocketAddress address, String motd, boolean restricted) {
        return snapProxy.constructServerInfo(name, address, motd, restricted);
    }

    @Override
    public CommandSender getConsole() {
        return snapProxy.getConsole();
    }

    @Override
    public File getPluginsFolder() {
        return snapProxy.getPluginsFolder();
    }

    @Override
    public TaskScheduler getScheduler() {
        return snapProxy.getScheduler();
    }

    @Override
    public int getOnlineCount() {
        return snapProxy.getOnlineCount();
    }

    @Override
    public void broadcast(String message) {
        snapProxy.broadcast(message);
    }

    @Override
    public void broadcast(BaseComponent... message) {
        snapProxy.broadcast(message);
    }

    @Override
    public void broadcast(BaseComponent message) {
        snapProxy.broadcast(message);
    }

    @Override
    public Collection<String> getDisabledCommands() {
        return snapProxy.getDisabledCommands();
    }

    @Override
    public ProxyConfig getConfig() {
        return snapProxy.getConfig();
    }

    @Override
    public Collection<ProxiedPlayer> matchPlayer(String match) {
        return snapProxy.matchPlayer(match);
    }

    @Override
    public Title createTitle() {
        return snapProxy.createTitle();
    }
}
