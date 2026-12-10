package org.bxteam.quark.fabric;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.impl.launch.FabricLauncher;
import net.fabricmc.loader.impl.launch.FabricLauncherBase;
import org.bxteam.quark.LibraryManager;
import org.bxteam.quark.logger.LogAdapter;
import org.bxteam.quark.logger.adapters.QuarkLogAdapter;
import org.bxteam.quark.logging.Slf4jLogger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static java.util.Objects.requireNonNull;

/**
 * Downloads, relocates and loads the dependencies of a Fabric mod.
 *
 * <p>Libraries are stored in {@code config/<mod id>/libs} and added to Fabric's class loader. Load them from a
 * {@code preLaunch} entrypoint, before any class that uses them is loaded; mixins cannot use them.</p>
 *
 * <pre>{@code
 * public final class MyModPreLaunch implements PreLaunchEntrypoint {
 *     @Override
 *     public void onPreLaunch() {
 *         new FabricLibraryManager("mymod").loadFromGradle();
 *     }
 * }
 * }</pre>
 */
public class FabricLibraryManager extends LibraryManager {
    private static final String DEFAULT_LIBS_DIRECTORY = "libs";

    /**
     * Creates a library manager that logs to an SLF4J logger named after the mod.
     *
     * @param modId the id from the mod's {@code fabric.mod.json}
     * @throws IllegalArgumentException if no mod with this id is loaded
     */
    public FabricLibraryManager(@NotNull String modId) {
        this(modId, LoggerFactory.getLogger(requireNonNull(modId, "Mod ID cannot be null")));
    }

    /**
     * Creates a library manager that logs to the given logger.
     *
     * @param modId the id from the mod's {@code fabric.mod.json}
     * @param logger the logger
     * @throws IllegalArgumentException if no mod with this id is loaded
     */
    public FabricLibraryManager(@NotNull String modId, @NotNull Logger logger) {
        this(modId, new QuarkLogAdapter(new Slf4jLogger(logger)), DEFAULT_LIBS_DIRECTORY);
    }

    /**
     * Creates a library manager with a custom log adapter and libraries directory.
     *
     * @param modId the id from the mod's {@code fabric.mod.json}
     * @param logAdapter the log adapter
     * @param librariesDirectoryName the directory under {@code config/<mod id>} libraries are stored in
     * @throws IllegalArgumentException if no mod with this id is loaded
     */
    public FabricLibraryManager(@NotNull String modId, @NotNull LogAdapter logAdapter, @NotNull String librariesDirectoryName) {
        super(builder(modId, logAdapter, librariesDirectoryName));
    }

    private static Builder builder(String modId, LogAdapter logAdapter, String librariesDirectoryName) {
        requireNonNull(modId, "Mod ID cannot be null");
        FabricLoader loader = FabricLoader.getInstance();
        ModContainer mod = loader.getModContainer(modId).orElseThrow(() -> new IllegalArgumentException(
                "No mod with id '" + modId + "' is loaded. Pass the id from your fabric.mod.json"));

        return LibraryManager.builder()
                .dataDirectory(loader.getConfigDir().resolve(modId))
                .librariesDirectory(librariesDirectoryName)
                .logAdapter(logAdapter)
                .appender(FabricLibraryManager::addToKnot)
                // all mods share Fabric's class loader, so a class loader lookup could find another mod's manifest
                .resources(path -> open(mod, path));
    }

    private static void addToKnot(Path jarPath) {
        FabricLauncher launcher = FabricLauncherBase.getLauncher();
        if (launcher == null) {
            throw new IllegalStateException("Fabric's launcher is not running. Create the FabricLibraryManager in a mod entrypoint such as preLaunch");
        }
        launcher.addToClassPath(jarPath);
    }

    @Nullable
    private static InputStream open(ModContainer mod, String resourcePath) {
        Optional<Path> path = mod.findPath(resourcePath);
        if (path.isEmpty() || !Files.isRegularFile(path.get())) {
            return null;
        }
        try {
            return Files.newInputStream(path.get());
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + resourcePath + " from mod " + mod.getMetadata().getId(), e);
        }
    }
}
