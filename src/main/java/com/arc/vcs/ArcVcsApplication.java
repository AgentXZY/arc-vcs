package com.arc.vcs;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.arc.vcs.commands.RootCommand;

import picocli.CommandLine;
import picocli.CommandLine.IFactory;

@SpringBootApplication
public class ArcVcsApplication implements CommandLineRunner, ExitCodeGenerator {

    private final RootCommand rootCommand;
    private final IFactory factory;
    private int exitCode;

    public ArcVcsApplication(RootCommand rootCommand, IFactory factory) {
        this.rootCommand = rootCommand;
        this.factory = factory;
    }

    public static void main(String[] args) {
        System.exit(SpringApplication.exit(SpringApplication.run(ArcVcsApplication.class, args)));
    }

    @Override
    public void run(String... args) throws Exception {
        exitCode = new CommandLine(rootCommand, factory).execute(args);
    }

    @Override
    public int getExitCode() {
        return exitCode;
    }
}