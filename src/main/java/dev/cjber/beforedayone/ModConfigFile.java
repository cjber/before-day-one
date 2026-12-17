package dev.cjber.beforedayone;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ModConfigFile {
  public static final String FILE_NAME = "before-dayone.json";
  private static final Logger LOGGER = LoggerFactory.getLogger("beforedayone");

  private ModConfigFile() {}

  public static ModConfig load(Path path) {
    if (!Files.isRegularFile(path)) {
      ModConfig defaults = ModConfig.defaults();
      save(path, defaults);
      return defaults;
    }
    try {
      return ModConfig.fromJson(Files.readString(path, StandardCharsets.UTF_8));
    } catch (IOException exception) {
      LOGGER.warn("Could not read {}; using default settings", path, exception);
      return ModConfig.defaults();
    }
  }

  public static void save(Path path, ModConfig config) {
    try {
      Path parent = path.getParent();
      if (parent != null) {
        Files.createDirectories(parent);
      }
      Files.writeString(path, config.toJson() + "\n", StandardCharsets.UTF_8);
    } catch (IOException exception) {
      LOGGER.warn("Could not write {}", path, exception);
    }
  }
}
