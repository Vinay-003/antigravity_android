package dev.phone.agn;

/**
 * Validates paths that are passed to {@code proot --bind} against shared storage,
 * and quotes values for a bash command line. Pure string work, no I/O.
 */
public final class Folder {

    private Folder() {
    }

    /**
     * Validates a path relative to shared storage and returns it with any
     * trailing slashes removed.
     *
     * @param relative relative path, e.g. {@code "Download/file.txt"}
     * @return the validated path
     * @throws IllegalArgumentException if the path is null/empty, absolute,
     *                                  contains a colon or control characters,
     *                                  traverses with {@code ..}, or points at
     *                                  {@code Android/data} or {@code Android/obb}
     */
    public static String checked(String relative) {
        if (relative == null || relative.isEmpty()) {
            throw new IllegalArgumentException("empty path");
        }
        if (relative.charAt(0) == '/') {
            throw new IllegalArgumentException("absolute path: " + relative);
        }
        if (relative.indexOf(':') >= 0) {
            throw new IllegalArgumentException("colon not allowed: " + relative);
        }
        for (int i = 0; i < relative.length(); i++) {
            char c = relative.charAt(i);
            if (c < 0x20 || c == 0x7f) {
                throw new IllegalArgumentException("control character in path");
            }
        }

        String p = relative;
        while (p.endsWith("/")) {
            p = p.substring(0, p.length() - 1);
        }
        if (p.isEmpty()) {
            throw new IllegalArgumentException("empty path");
        }

        String[] segments = p.split("/", -1);
        for (int i = 0; i < segments.length; i++) {
            String s = segments[i];
            if (s.isEmpty() || ".".equals(s)) {
                throw new IllegalArgumentException("empty or '.' segment: " + relative);
            }
            if ("..".equals(s)) {
                throw new IllegalArgumentException("traversal: " + relative);
            }
            if (s.equalsIgnoreCase("Android") && i + 1 < segments.length) {
                String next = segments[i + 1];
                if (next.equalsIgnoreCase("data") || next.equalsIgnoreCase("obb")) {
                    throw new IllegalArgumentException("Android/data and Android/obb are off limits: " + relative);
                }
            }
        }
        return p;
    }

    /**
     * Quotes {@code s} as a single-quoted bash word, so spaces, globs and
     * dollar signs survive the shell untouched.
     *
     * @param s raw value
     * @return the shell-quoted value
     * @throws IllegalArgumentException if s is null
     */
    public static String quote(String s) {
        if (s == null) {
            throw new IllegalArgumentException("null value");
        }
        StringBuilder b = new StringBuilder(s.length() + 2);
        b.append('\'');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\'') {
                b.append("'\\''");
            } else {
                b.append(c);
            }
        }
        b.append('\'');
        return b.toString();
    }
}
