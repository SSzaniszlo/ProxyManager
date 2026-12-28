package me.sszaniszlo.ProxyManager;

import org.bukkit.plugin.java.JavaPlugin;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class Main extends JavaPlugin {

    final String IP = "IP";
    final String USER = "USER";
    final String KEY_PATH = "KEY_PATH";

    ProcessBuilder processBuilder;
    Proxy proxy;

    private boolean stopped;

    @Override
    public void onEnable() {
        processBuilder = new ProcessBuilder();
        File configFile = new File("proxy.conf");
        proxy = getProxy(configFile);

        if (proxy != null) {
            processBuilder.command(proxy.getCommand());
            startProcess();
        } else {
            getLogger().severe("Proxy is null.");
        }

        this.getServer().getPluginCommand("proxy").setExecutor(new Commands(proxy, this));
    }

    @Override
    public void onDisable() {
        stopProxy();
    }

    Proxy getProxy(File configFile) {

        if (!configFile.exists()) {
            getLogger().warning("No proxy config file found, won't start proxy.");
            try {
                configFile.createNewFile();
            } catch (IOException e) {
                getLogger().severe("Failed to create config file");
            }
            return null;
        }

        String ip = null;
        String user = null;
        Path keyPath = null;

        try {
            Scanner scanner = new Scanner(configFile);

            while (scanner.hasNextLine()) {
                String[] line = scanner.nextLine().split("=");

                String key = line[0];
                String value = line[1];

                switch (key) {
                    case IP:
                        ip = value.strip();
                        break;
                    case USER:
                        user = value.strip();
                        break;
                    case KEY_PATH:
                        keyPath = new File(value.strip()).toPath();
                        break;
                    default:
                        break;
                }

            }

        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }

       if (ip == null || user == null || keyPath == null) return null;

       return new Proxy(ip, user, keyPath);
    }

    public synchronized void startProcess() {

        stopped = false;

        getLogger().info("Attempting to start proxy.");
        try {
            Process process = processBuilder.start();
            process.onExit().thenAccept(this::handleExit);
            logErrors(process);
            processBuilder.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            proxy.setProcess(process);
            getLogger().info("Proxy started successfully");
        } catch (IOException e) {
            getLogger().severe("Failed to start proxy process, will not retry: " + e.getMessage());
        }
    }

    private synchronized void handleExit(Process exited) {

        if (stopped) {
            getLogger().info("Stopped proxy.");
            return;
        }

        getLogger().severe("Process exited with code " + exited.exitValue());
        CompletableFuture.delayedExecutor(2, TimeUnit.SECONDS).execute(this::startProcess);
    }

    private void logErrors(Process process) {
        CompletableFuture.runAsync(() -> {
            try (BufferedReader reader = process.errorReader()) { // Java 17+
                String line;
                while ((line = reader.readLine()) != null) {
                    getLogger().warning("[ssh] " + line);
                }
            } catch (IOException e) {
                getLogger().warning("Could not read ssh errors: " + e.getMessage());
            }
        }, task -> new Thread(task, "ssh-stderr").start());
    }

    public synchronized void stopProxy() {
        stopped = true;
        proxy.getProcess().destroy();
    }



}