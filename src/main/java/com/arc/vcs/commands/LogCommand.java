package com.arc.vcs.commands;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import org.springframework.stereotype.Component;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Component
@Command(
    name = "log",
    description = "Shows the commit history."
)
public class LogCommand implements Runnable {

    @Option(names = {"--oneline"}, description = "Display log output in a compact single-line format.")
    private boolean oneline;

    @Override
    public void run() {
        File headFile = new File(".arc/HEAD");
        if (!headFile.exists()) {
            System.out.println("No commits yet.");
            return;
        }

        try {
            String currentHash = Files.readString(headFile.toPath()).trim();

            while (currentHash != null && !currentHash.isEmpty()) {
                File commitFile = new File(".arc/objects/" + currentHash);
                if (!commitFile.exists()) break;

                String content = Files.readString(commitFile.toPath());
                String[] lines = content.split("\n");

                String parent = "";
                String timestamp = "";
                String message = "";

                for (String line : lines) {
                    if (line.startsWith("parent: ")) parent = line.substring(8).trim();
                    if (line.startsWith("timestamp: ")) timestamp = line.substring(11).trim();
                    if (line.startsWith("message: ")) message = line.substring(9).trim();
                }

                if (oneline) {
                    System.out.println(currentHash.substring(0, 7) + " " + message);
                } else {
                    System.out.println("commit " + currentHash);
                    System.out.println("Date:   " + (timestamp.isEmpty() ? "N/A" : new java.util.Date(Long.parseLong(timestamp))));
                    System.out.println("\n    " + message + "\n");
                }

                currentHash = parent;
            }
        } catch (IOException e) {
            System.err.println("❌ Failed to read commit log: " + e.getMessage());
        }
    }
}