package com.arc.vcs.commands;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

import org.springframework.stereotype.Component;
import com.arc.vcs.util.HashUtils;

import picocli.CommandLine.Command;

@Component
@Command(
    name = "status",
    description = "Displays staged files, unstaged changes, and untracked files."
)
public class StatusCommand implements Runnable {

    private static final String RESET = "\u001B[0m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";

    @Override
    public void run() {
        File arcDir = new File(".arc");
        if (!arcDir.exists()) {
            System.err.println("❌ Error: Not an ARC repository. Run 'arc init' first.");
            return;
        }

        try {
            Set<String> ignorePatterns = loadIgnorePatterns();
            Map<String, String> committedFiles = getCommittedFiles();
            Map<String, String> stagedFiles = getStagedFiles();

            List<String> unstagedModified = new ArrayList<>();
            List<String> untracked = new ArrayList<>();

            List<File> allFiles = new ArrayList<>();
            collectFiles(new File("."), allFiles, ignorePatterns);

            for (File file : allFiles) {
                String pathStr = normalizePath(file.getPath());
                byte[] content = Files.readAllBytes(file.toPath());
                String currentHash = HashUtils.sha1(content);

                if (stagedFiles.containsKey(pathStr)) {
                    String stagedHash = stagedFiles.get(pathStr);
                    if (!stagedHash.equals(currentHash)) {
                        unstagedModified.add(pathStr);
                    }
                } else if (committedFiles.containsKey(pathStr)) {
                    String committedHash = committedFiles.get(pathStr);
                    if (!committedHash.equals(currentHash)) {
                        unstagedModified.add(pathStr);
                    }
                } else {
                    untracked.add(pathStr);
                }
            }

            System.out.println("On branch main\n");

            if (!stagedFiles.isEmpty()) {
                System.out.println("Changes to be committed:");
                System.out.println("  (use \"arc commit -m ...\" to commit)");
                for (String path : stagedFiles.keySet()) {
                    System.out.println("        " + GREEN + "staged:   " + path + RESET);
                }
                System.out.println();
            }

            if (!unstagedModified.isEmpty()) {
                System.out.println("Changes not staged for commit:");
                System.out.println("  (use \"arc add <file>...\" to update what will be committed)");
                for (String path : unstagedModified) {
                    System.out.println("        " + RED + "modified: " + path + RESET);
                }
                System.out.println();
            }

            if (!untracked.isEmpty()) {
                System.out.println("Untracked files:");
                System.out.println("  (use \"arc add <file>...\" to include in what will be committed)");
                for (String path : untracked) {
                    System.out.println("        " + RED + path + RESET);
                }
                System.out.println();
            }

            if (stagedFiles.isEmpty() && unstagedModified.isEmpty() && untracked.isEmpty()) {
                System.out.println("nothing to commit, working tree clean");
            }

        } catch (IOException e) {
            System.err.println("❌ Error checking status: " + e.getMessage());
        }
    }

    private Set<String> loadIgnorePatterns() throws IOException {
        Set<String> patterns = new HashSet<>();
        // Default internal ignores
        patterns.add(".arc");
        patterns.add("target");
        patterns.add(".git");

        File ignoreFile = new File(".arcignore");
        if (ignoreFile.exists()) {
            List<String> lines = Files.readAllLines(ignoreFile.toPath());
            for (String line : lines) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    patterns.add(trimmed);
                }
            }
        }
        return patterns;
    }

    private Map<String, String> getCommittedFiles() throws IOException {
        Map<String, String> map = new HashMap<>();
        File headFile = new File(".arc/HEAD");
        if (!headFile.exists()) return map;

        String headHash = Files.readString(headFile.toPath()).trim();
        File commitObject = new File(".arc/objects/" + headHash);
        if (!commitObject.exists()) return map;

        List<String> lines = Files.readAllLines(commitObject.toPath());
        boolean readingTree = false;
        for (String line : lines) {
            if (line.equals("--- TREE ---")) {
                readingTree = true;
                continue;
            }
            if (readingTree && !line.trim().isEmpty()) {
                String[] parts = line.split(" ");
                if (parts.length == 2) {
                    map.put(parts[0], parts[1]);
                }
            }
        }
        return map;
    }

    private Map<String, String> getStagedFiles() throws IOException {
        Map<String, String> map = new LinkedHashMap<>();
        File indexFile = new File(".arc/index");
        if (!indexFile.exists() || indexFile.length() == 0) return map;

        List<String> lines = Files.readAllLines(indexFile.toPath());
        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split(" ");
            if (parts.length == 2) {
                map.put(parts[0], parts[1]);
            }
        }
        return map;
    }

    private void collectFiles(File dir, List<File> fileList, Set<String> ignorePatterns) {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File f : files) {
            String name = f.getName();
            String normalizedPath = normalizePath(f.getPath());

            if (isIgnored(name, normalizedPath, ignorePatterns)) {
                continue;
            }

            if (f.isDirectory()) {
                collectFiles(f, fileList, ignorePatterns);
            } else {
                fileList.add(f);
            }
        }
    }

    private boolean isIgnored(String fileName, String relativePath, Set<String> ignorePatterns) {
        for (String pattern : ignorePatterns) {
            // Direct match
            if (fileName.equalsIgnoreCase(pattern) || relativePath.equalsIgnoreCase(pattern)) {
                return true;
            }
            // Directory prefix match (.settings, .mvn, etc.)
            if (relativePath.startsWith(pattern + "/") || relativePath.startsWith(pattern + "\\")) {
                return true;
            }
            // Extension match (*.prefs, *.classpath)
            if (pattern.startsWith("*.") && fileName.endsWith(pattern.substring(1))) {
                return true;
            }
        }
        return false;
    }

    private String normalizePath(String path) {
        if (path.startsWith(".\\") || path.startsWith("./")) {
            return path.substring(2);
        }
        return path;
    }
}