package com.arc.vcs.commands;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

import org.springframework.stereotype.Component;
import com.arc.vcs.util.HashUtils;

import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

@Component
@Command(
    name = "add",
    description = "Stages files or directories into the object store."
)
public class AddCommand implements Runnable {

    @Parameters(index = "0", description = "File or directory to stage (use '.' for all).")
    private String targetPath;

    @Override
    public void run() {
        File arcDir = new File(".arc");
        if (!arcDir.exists()) {
            System.err.println("❌ Error: Not an ARC repository. Run 'arc init' first.");
            return;
        }

        File target = new File(targetPath);
        if (!target.exists()) {
            System.err.println("❌ Error: Path not found: " + targetPath);
            return;
        }

        try {
            stagePath(target);
        } catch (IOException e) {
            System.err.println("❌ Error staging files: " + e.getMessage());
        }
    }

    private void stagePath(File file) throws IOException {
        if (file.getName().equals(".arc") || file.getName().equals("target") || file.getName().startsWith(".")) {
            return; // Skip internal tracking files and build outputs
        }

        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    stagePath(child);
                }
            }
        } else if (file.isFile()) {
            byte[] content = Files.readAllBytes(file.toPath());
            String hash = HashUtils.sha1(content);

            File objectFile = new File(".arc/objects/" + hash);
            if (!objectFile.exists()) {
                Files.copy(file.toPath(), objectFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            String normalizedPath = file.getPath().startsWith(".\\") || file.getPath().startsWith("./") 
            	    ? file.getPath().substring(2) 
            	    : file.getPath();

            	File indexFile = new File(".arc/index");
            	try (FileWriter writer = new FileWriter(indexFile, true)) {
            	    writer.write(normalizedPath + " " + hash + "\n");
            	}
            System.out.println("🔒 Staged: " + file.getPath() + " [" + hash.substring(0, 7) + "]");
        }
    }
}