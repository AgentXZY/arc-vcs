package com.arc.vcs.commands;

import org.springframework.stereotype.Component;
import picocli.CommandLine.Command;

@Component
@Command(
    name = "arc",
    mixinStandardHelpOptions = true,
    version = "ARC VCS 1.0.0",
    description = "Lightweight version control system built from scratch.",
    subcommands = {
        InitCommand.class,
        AddCommand.class,
        CommitCommand.class,
        LogCommand.class,
        StatusCommand.class  // <--- Registered StatusCommand
    }
)
public class RootCommand implements Runnable {
    @Override
    public void run() {
        System.out.println("⚡ ARC VCS v1.0.0 - Use --help to view available commands.");
    }
}