package com.arc.vcs.commands;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;

import org.springframework.stereotype.Component;
import com.arc.vcs.util.HashUtils;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Component
@Command(
    name = "commit",
    description = "Saves staged index snapshot as a commit object."
)
public class CommitCommand implements Runnable {

    @Option(names = {"-m", "--message"}, required = true, description = "Commit message")
    private String message;

    @Override
    public void run() {
        File indexFile = new File(".arc/index");
        File headFile = new File(".arc/HEAD");

        if (!indexFile.exists() || indexFile.length() == 0) {
            System.out.println("Nothing to commit (working tree clean / index empty).");
            return;
        }

        try {
            // Read parent commit hash if it exists
            String parentHash = "";
            if (headFile.exists()) {
                parentHash = Files.readString(headFile.toPath()).trim();
            }

            // Construct Commit Object Metadata
            String indexContent = Files.readString(indexFile.toPath());
            long timestamp = System.currentTimeMillis();
            
            StringBuilder commitData = new StringBuilder();
            commitData.append("parent: ").append(parentHash).append("\n");
            commitData.append("timestamp: ").append(timestamp).append("\n");
            commitData.append("message: ").append(message).append("\n\n");
            commitData.append("--- TREE ---\n");
            commitData.append(indexContent);

            // Hash the Commit metadata
            String commitHash = HashUtils.sha1(commitData.toString().getBytes());

            // Write commit to .arc/objects/<commitHash>
            File commitObject = new File(".arc/objects/" + commitHash);
            Files.writeString(commitObject.toPath(), commitData.toString());

            // Update HEAD pointer
            Files.writeString(headFile.toPath(), commitHash);

            // Clear index after successful commit
            new FileWriter(indexFile, false).close();

            System.out.println("[" + commitHash.substring(0, 7) + "] " + message);

        } catch (IOException e) {
            System.err.println("❌ Commit failed: " + e.getMessage());
        }
    }
}