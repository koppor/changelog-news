package io.github.koppor.changelognews;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/// The `git` binary, run in `directory`.
record Git(Path directory) {

    /// The output lines of `git args...`; a non-zero exit is an [IOException]. Git's own complaint goes to the terminal.
    List<String> lines(String... args) throws IOException, InterruptedException {
        List<String> command = new ArrayList<>(List.of("git"));
        command.addAll(List.of(args));
        Process process = new ProcessBuilder(command).directory(directory.toFile())
                                                     .redirectError(ProcessBuilder.Redirect.INHERIT)
                                                     .start();
        // Git writes file contents and names as UTF-8, whatever the platform's own encoding.
        List<String> output = process.inputReader(StandardCharsets.UTF_8).lines().toList();
        if (process.waitFor() != 0) {
            throw new IOException("git " + String.join(" ", args) + " failed");
        }
        return output;
    }
}
