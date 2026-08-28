package com.arc.vcs.commands;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

import org.springframework.stereotype.Component;
import com.arc.vcs.util.HashUtils;

import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

@Component
@Command(name = "add", description = "Stages files for commit.")
public class AddCommand implements Runnable {

    @Parameters(index = "0", description = "File or directory to stage")
    private String path;

    @Override
    public void run() {
        File file = new File(path);
        if (!file.exists()) {
            System.err.println("❌ File not found: " + path);
            return;
        }

        try {
            Map<String, String> indexMap = loadIndex();

            if (file.isDirectory()) {
                stageDirectory(file, indexMap);
            } else {
                stageFile(file, indexMap);
            }

            saveIndex(indexMap);
            System.out.println("✅ Staged files successfully.");
        } catch (IOException e) {
            System.err.println("❌ Error staging file: " + e.getMessage());
        }
    }

    private void stageFile(File f, Map<String, String> indexMap) throws IOException {
        String cleanPath = normalize(f.getPath());
        byte[] content = Files.readAllBytes(f.toPath());
        String hash = HashUtils.sha1(content);

        // Store blob object
        File objectFile = new File(".arc/objects/" + hash);
        if (!objectFile.exists()) {
            Files.write(objectFile.toPath(), content);
        }

        indexMap.put(cleanPath, hash);
    }

    private void stageDirectory(File dir, Map<String, String> indexMap) throws IOException {
        File[] files = dir.listFiles();
        if (files == null) return;

        for (File f : files) {
            if (f.getName().equals(".arc") || f.getName().equals("target") || f.getName().startsWith(".")) {
                continue;
            }
            if (f.isDirectory()) {
                stageDirectory(f, indexMap);
            } else {
                stageFile(f, indexMap);
            }
        }
    }

    private Map<String, String> loadIndex() throws IOException {
        Map<String, String> map = new LinkedHashMap<>();
        File indexFile = new File(".arc/index");
        if (!indexFile.exists()) return map;

        List<String> lines = Files.readAllLines(indexFile.toPath());
        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split(" ");
            if (parts.length == 2) {
                map.put(normalize(parts[0]), parts[1]);
            }
        }
        return map;
    }

    private void saveIndex(Map<String, String> indexMap) throws IOException {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, String> entry : indexMap.entrySet()) {
            lines.add(entry.getKey() + " " + entry.getValue());
        }
        Files.write(new File(".arc/index").toPath(), lines);
    }

    private String normalize(String p) {
        String clean = p.replace("\\", "/");
        if (clean.startsWith("./")) return clean.substring(2);
        return clean;
    }
}