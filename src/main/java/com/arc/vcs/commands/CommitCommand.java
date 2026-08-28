package com.arc.vcs.commands;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

import org.springframework.stereotype.Component;
import com.arc.vcs.util.HashUtils;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Component
@Command(name = "commit", description = "Saves staged changes.")
public class CommitCommand implements Runnable {

    @Option(names = {"-m", "--message"}, required = true, description = "Commit message")
    private String message;

    @Override
    public void run() {
        File indexFile = new File(".arc/index");
        if (!indexFile.exists() || indexFile.length() == 0) {
            System.out.println("Nothing staged to commit.");
            return;
        }

        try {
            List<String> indexLines = Files.readAllLines(indexFile.toPath());
            StringBuilder treeContent = new StringBuilder();

            for (String line : indexLines) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(" ");
                if (parts.length == 2) {
                    treeContent.append(normalize(parts[0])).append(" ").append(parts[1]).append("\n");
                }
            }

            // Create commit object metadata
            String parentHash = getHeadHash();
            StringBuilder commitData = new StringBuilder();
            commitData.append("parent: ").append(parentHash != null ? parentHash : "null").append("\n");
            commitData.append("message: ").append(message).append("\n");
            commitData.append("timestamp: ").append(System.currentTimeMillis()).append("\n");
            commitData.append("--- TREE ---\n");
            commitData.append(treeContent);

            String commitHash = HashUtils.sha1(commitData.toString().getBytes());

            // Save commit object
            File commitObject = new File(".arc/objects/" + commitHash);
            Files.writeString(commitObject.toPath(), commitData.toString());

            // Update HEAD
            Files.writeString(new File(".arc/HEAD").toPath(), commitHash);

            // Clear index after commit
            Files.writeString(indexFile.toPath(), "");

            System.out.println("[" + commitHash.substring(0, 7) + "] " + message);

        } catch (IOException e) {
            System.err.println("❌ Error creating commit: " + e.getMessage());
        }
    }

    private String getHeadHash() throws IOException {
        File head = new File(".arc/HEAD");
        if (!head.exists()) return null;
        String content = Files.readString(head.toPath()).trim();
        return content.isEmpty() ? null : content;
    }

    private String normalize(String p) {
        String clean = p.replace("\\", "/");
        if (clean.startsWith("./")) return clean.substring(2);
        return clean;
    }
}