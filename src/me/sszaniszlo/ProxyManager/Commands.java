package me.sszaniszlo.ProxyManager;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jspecify.annotations.NonNull;

public class Commands implements CommandExecutor {

    Proxy proxy;
    Main main;
    public Commands(Proxy proxy, Main main) {
        this.proxy = proxy;
        this.main = main;
    }


    @Override
    public boolean onCommand(@NonNull CommandSender commandSender, @NonNull Command command, @NonNull String s, String @NonNull [] strings) {

        if (!s.equalsIgnoreCase("proxy")) return false;

        if (strings.length == 0) {help(commandSender); return false;}

        String argument = strings[0];
        if (argument.equalsIgnoreCase("help")) {help(commandSender); return false;}
        if (argument.equalsIgnoreCase("status")) {status(commandSender); return false;}
        if (argument.equalsIgnoreCase("start")) {start(commandSender); return false;}
        if (argument.equalsIgnoreCase("stop")) {stop(commandSender); return false;}

        return false;
    }

    void help(CommandSender commandSender) {
        commandSender.sendMessage("Help message.");
    }

    void status(CommandSender commandSender) {
        if (proxy.getProcess() != null && proxy.getProcess().isAlive()) {
            commandSender.sendMessage("Proxy is " + ChatColor.GREEN + "UP");
        } else {
            commandSender.sendMessage("Proxy is " + ChatColor.RED + "DOWN");
        }
    }

    void start(CommandSender commandSender) {
        if (proxy.getProcess() != null && proxy.getProcess().isAlive()) {
            commandSender.sendMessage("Proxy already up");
            return;
        }
        main.startProcess();
        commandSender.sendMessage("Started proxy.");
    }

    void stop(CommandSender commandSender) {
        main.stopProxy();
        commandSender.sendMessage("Stopped proxy.");
    }
}
