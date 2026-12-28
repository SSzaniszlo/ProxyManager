package me.sszaniszlo.ProxyManager;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public class Proxy {

    private final String ip;
    private final String user;
    private final Path keyPath;

    private Process process;

    public Proxy(String ip, String user, Path keyPath) {
        this.ip = ip;
        this.user = user;
        this.keyPath = keyPath;
    }

    public void setProcess(Process p) {
        process = p;
    }

    public Process getProcess() {
        return process;
    }

    public List<String> getCommand() {
        return List.of(
            "ssh",
            "-i",
            keyPath.toString(),
            "-N",
            "-n",
            "-o", "ServerAliveInterval=30",
            "-o", "ExitOnForwardFailure=yes",
            "-o", "BatchMode=yes",
            "-o", "StrictHostKeyChecking=accept-new",
            "-R", "0.0.0.0:25565:localhost:25565",
            user + "@" + ip
        );
    }
}
