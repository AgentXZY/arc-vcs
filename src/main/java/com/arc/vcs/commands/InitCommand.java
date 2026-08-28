package com.arc.vcs.commands;

import java.io.File;
import java.io.IOException;

import org.springframework.stereotype.Component;

import picocli.CommandLine.Command;

@Component
@Command(
    name = "init",
    description = "Initializes a new, empty ARC repository in the current directory."
)
public class InitCommand implements Runnable {

    @Override
    public void run() {
        File arcDir = new File(".arc");
        File objectsDir = new File(".arc/objects");
        File indexFile = new File(".arc/index");

        if (arcDir.exists()) {
            System.out.println("⚠️ Reinitialized existing ARC repository in " + arcDir.getAbsolutePath());
            return;
        }

        boolean createdDirs = arcDir.mkdir() && objectsDir.mkdir();

        try {
            boolean createdIndex = indexFile.createNewFile();
            if (createdDirs && createdIndex) {
                System.out.println("Initialized empty ARC repository in " + arcDir.getAbsolutePath());
            } else {
                System.err.println("❌ Error: Failed to create repository structure.");
            }
        } catch (IOException e) {
            System.err.println("❌ Error creating index file: " + e.getMessage());
        }
    }
}