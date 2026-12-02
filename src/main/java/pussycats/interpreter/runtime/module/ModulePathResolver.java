package pussycats.interpreter.runtime.module;

import pussycats.interpreter.runtime.stack.CallStackFrame;

import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class ModulePathResolver {

    private ModulePathResolver() {}

    public static Path resolve(String rawPath, String currentSourceName) {
        Path path = Paths.get(rawPath);
        if (!path.isAbsolute()) {
            if (!currentSourceName.equals(CallStackFrame.UNKNOWN_SOURCE)) {
                Path currentFile = Paths.get(currentSourceName);
                Path parent = currentFile.getParent();
                if (parent != null) {
                    path = parent.resolve(path);
                }
            }
        }
        return path.toAbsolutePath().normalize();
    }

    public static String captureSourceName(String raw) {
        if (raw == null || raw.isEmpty()) {
            return CallStackFrame.UNKNOWN_SOURCE;
        }
        if (raw.startsWith("<") && raw.endsWith(">")) {
            return raw;
        }
        boolean windowsDrive = raw.length() >= 3
                && Character.isLetter(raw.charAt(0))
                && raw.charAt(1) == ':'
                && (raw.charAt(2) == '\\' || raw.charAt(2) == '/');
        if (!windowsDrive && raw.matches("^[A-Za-z][A-Za-z0-9+.-]*:.*")) {
            return raw;
        }
        try {
            return Paths.get(raw).toAbsolutePath().normalize().toString();
        } catch (InvalidPathException e) {
            return raw;
        }
    }
}