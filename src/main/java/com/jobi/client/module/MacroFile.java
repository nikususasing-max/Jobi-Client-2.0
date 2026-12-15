package com.jobi.client.module;

import com.jobi.client.modules.Macro;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;

/** Reads your own chat/command macros from config/jobi-macros.txt, one per line: Name=/command or message. */
public final class MacroFile {
    private MacroFile() {}

    public static List<Macro> load() {
        List<Macro> out = new ArrayList<>();
        Path file = FabricLoader.getInstance().getConfigDir().resolve("jobi-macros.txt");
        try {
            if (!Files.exists(file)) {
                Files.writeString(file, String.join("\n",
                        "# Jobi Client macros. One per line:  Name=/command   or   Name=chat message",
                        "# Each one shows up in the Macros panel. Bind a key to it there.",
                        "# Examples (remove the # to use them):",
                        "# Home=/home",
                        "# Hello=gg",
                        "") , StandardCharsets.UTF_8);
                return out;
            }
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                line = line.strip();
                int eq = line.indexOf('=');
                if (line.isEmpty() || line.startsWith("#") || eq <= 0 || eq == line.length() - 1) continue;
                out.add(new Macro.Chat(line.substring(0, eq).strip(), line.substring(eq + 1).strip()));
            }
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
        }
        return out;
    }
}
