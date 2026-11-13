package com.teamname.mazegame.lwjgl3;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;

/**
 * Ensures JVM starts with -XstartOnFirstThread when executed on macOS.
 */
public class StartupHelper {
    private static final String JVM_RESTARTED_ARG = "jvmIsRestarted";

    private StartupHelper() {}

    public static boolean startNewJvmIfRequired() {
        String osName = System.getProperty("os.name").toLowerCase();
        if (!osName.contains("mac")) {
            return false;
        }

        if (System.getProperty(JVM_RESTARTED_ARG) != null) {
            return false;
        }

        long pid = ManagementFactory.getRuntimeMXBean().getPid();
        List<String> jvmArgs = ManagementFactory.getRuntimeMXBean().getInputArguments();
        boolean hasStartOnFirstThread = false;
        for (String jvmArg : jvmArgs) {
            if (jvmArg.contains("-XstartOnFirstThread")) {
                hasStartOnFirstThread = true;
                break;
            }
        }

        if (hasStartOnFirstThread) {
            return false;
        }

        List<String> command = new ArrayList<>();
        String javaHome = System.getProperty("java.home");
        command.add(javaHome + File.separator + "bin" + File.separator + "java");
        command.add("-XstartOnFirstThread");
        command.add("-D" + JVM_RESTARTED_ARG + "=true");
        command.addAll(jvmArgs);
        command.add(System.getProperty("java.class.path"));
        command.add(Lwjgl3Launcher.class.getName());

        try {
            new ProcessBuilder(command).inheritIO().start();
        } catch (Exception e) {
            return false;
        }
        return true;
    }
}
