package org.bxteam.quark.fabric;

import net.fabricmc.loader.impl.launch.FabricLauncher;
import net.fabricmc.loader.impl.launch.FabricLauncherBase;
import org.bxteam.quark.LibraryManager;
import org.bxteam.quark.classloader.ClassLoaderAppender;
import org.bxteam.quark.classloader.ClassLoaderAppenderProvider;
import org.jetbrains.annotations.NotNull;

/**
 * Turns {@code LibraryManager.builder().plugin(mod)} on Fabric into an error that points to {@link FabricLibraryManager}.
 */
public class FabricClassLoaderAppenderProvider implements ClassLoaderAppenderProvider {
    private static final String LAUNCHER_CLASS = "net.fabricmc.loader.impl.launch.FabricLauncherBase";

    @Override
    public boolean supports(@NotNull Object plugin) {
        ClassLoader classLoader = plugin.getClass().getClassLoader();
        try {
            Class.forName(LAUNCHER_CLASS, false, classLoader);
        } catch (ClassNotFoundException e) {
            return false;
        }
        FabricLauncher launcher = FabricLauncherBase.getLauncher();
        return launcher != null && launcher.getTargetClassLoader() == classLoader;
    }

    @Override
    @NotNull
    public ClassLoaderAppender create(@NotNull Object plugin, @NotNull LibraryManager libraryManager) {
        // plugin(...) reads the manifest through the class loader, which on Fabric is shared by every mod
        throw new IllegalStateException("On Fabric all mods share one class loader. Create the manager with "
                + "new FabricLibraryManager(\"<mod id>\") instead of LibraryManager.builder().plugin(...)");
    }
}
