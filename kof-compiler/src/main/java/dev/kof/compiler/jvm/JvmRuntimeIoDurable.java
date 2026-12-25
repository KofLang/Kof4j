package dev.kof.compiler.jvm;

/**
 * #1239 item 5: durable and NOFOLLOW io faces for the JVM runtime
 * (refactored into its own fragment to stay under the 500-line gate):
 *  - kof_io_write_text_durable: write a temp file in the target's directory
 *    (CREATE_NEW + NOFOLLOW), fsync it, atomic-rename over the target, fsync
 *    the parent directory;
 *  - kof_io_file_fsync: fsync a file opened NOFOLLOW;
 *  - kof_io_read_text_no_follow: read a file opened NOFOLLOW (null when the
 *    path is missing or a symlink).
 */
public final class JvmRuntimeIoDurable {

    private JvmRuntimeIoDurable() {}

    static String source() {
        return """
                // ── #1239 item 5: durable / NOFOLLOW io ──────────────────
                public static int kof_io_write_text_durable(String path, String content) {
                    try {
                        java.nio.file.Path target = p(path).toAbsolutePath();
                        java.nio.file.Path dir = target.getParent();
                        if (dir == null) return 0;
                        java.nio.file.Path tmp = dir.resolve("." + target.getFileName()
                                + ".kof-tmp-" + System.nanoTime() + "-" + Thread.currentThread().threadId());
                        try {
                            try (java.nio.channels.FileChannel ch = java.nio.channels.FileChannel.open(tmp,
                                    java.nio.file.StandardOpenOption.CREATE_NEW,
                                    java.nio.file.StandardOpenOption.WRITE,
                                    java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
                                java.nio.ByteBuffer buf = java.nio.ByteBuffer.wrap(
                                        content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                                while (buf.hasRemaining()) ch.write(buf);
                                ch.force(true);
                            }
                            try {
                                java.nio.file.Files.move(tmp, target,
                                        java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                                java.nio.file.Files.move(tmp, target,
                                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                            }
                            try (java.nio.channels.FileChannel dch = java.nio.channels.FileChannel.open(dir,
                                    java.nio.file.StandardOpenOption.READ)) {
                                dch.force(true);
                            }
                            return 1;
                        } catch (Exception e) {
                            try { java.nio.file.Files.deleteIfExists(tmp); } catch (Exception ignored) {
                            }
                            return 0;
                        }
                    } catch (Exception e) {
                        return 0;
                    }
                }

                public static int kof_io_file_fsync(String path) {
                    try (java.nio.channels.FileChannel ch = java.nio.channels.FileChannel.open(p(path),
                            java.nio.file.StandardOpenOption.READ,
                            java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
                        ch.force(true);
                        return 1;
                    } catch (Exception e) {
                        return 0;
                    }
                }

                public static String kof_io_read_text_no_follow(String path) {
                    try (java.nio.channels.FileChannel ch = java.nio.channels.FileChannel.open(p(path),
                            java.nio.file.StandardOpenOption.READ,
                            java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
                        long size = ch.size();
                        if (size > Integer.MAX_VALUE) return null;
                        java.nio.ByteBuffer buf = java.nio.ByteBuffer.allocate((int) size);
                        while (buf.hasRemaining() && ch.read(buf) >= 0) {
                            // loop until EOF / buffer full
                        }
                        return new String(buf.array(), 0, buf.position(), java.nio.charset.StandardCharsets.UTF_8);
                    } catch (Exception e) {
                        return null;
                    }
                }
        """;
    }
}
