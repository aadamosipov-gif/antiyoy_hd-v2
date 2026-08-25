package yio.tro.onliyoy.tools.atlas;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Deterministic, headless replacement for the upstream Swing atlas button. */
public final class AtlasTool {

    private static final String STRUCTURE_NAME = "atlas_structure.txt";
    private static final String TEXTURE_NAME = "atlas_texture.png";

    private AtlasTool() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2 || !("--verify".equals(args[0]) || "--write".equals(args[0]))) {
            throw new IllegalArgumentException("Usage: AtlasTool (--verify|--write) <assets-directory>");
        }
        boolean write = "--write".equals(args[0]);
        Path assetsRoot = Paths.get(args[1]).toAbsolutePath().normalize();
        List<Path> manifests = findManifests(assetsRoot);
        int reproducible = 0;
        int packedOnly = 0;
        for (Path manifest : manifests) {
            Path directory = manifest.getParent();
            if (hasSourceSprites(directory)) {
                verifyOrWrite(directory, write);
                reproducible++;
            } else {
                validatePackedOnly(directory);
                packedOnly++;
            }
        }
        System.out.println((write ? "Rebuilt " : "Verified ") + reproducible
                + " reproducible atlases; validated " + packedOnly + " packed-only manifests.");
    }

    static void verifyOrWrite(Path directory, boolean write) throws IOException {
        AtlasManifest committed = AtlasManifest.read(directory.resolve(STRUCTURE_NAME));
        AtlasManifest generated = AtlasManifest.fromSprites(directory, committed.compression, committed.width);
        if (!write && !committed.entries.equals(generated.entries)) {
            throw new IllegalStateException("Atlas layout is stale: " + directory);
        }

        BufferedImage generatedImage = generated.render(directory);
        Path texture = directory.resolve(TEXTURE_NAME);
        if (write) {
            Path temporary = Files.createTempFile(directory, "atlas_texture-", ".png");
            try {
                ImageIO.write(generatedImage, "png", temporary.toFile());
                Files.move(temporary, texture, StandardCopyOption.REPLACE_EXISTING);
                Files.write(directory.resolve(STRUCTURE_NAME),
                        generated.encode(committed.lineSeparator).getBytes(StandardCharsets.UTF_8));
            } finally {
                Files.deleteIfExists(temporary);
            }
        } else {
            BufferedImage committedImage = readImage(texture);
            assertSamePixels(committedImage, generatedImage, texture);
        }
    }

    private static void validatePackedOnly(Path directory) throws IOException {
        AtlasManifest manifest = AtlasManifest.read(directory.resolve(STRUCTURE_NAME));
        BufferedImage texture = readImage(directory.resolve(TEXTURE_NAME));
        for (AtlasEntry entry : manifest.entries) {
            if (entry.x < 0 || entry.y < 0 || entry.width < 1 || entry.height < 1
                    || entry.x + entry.width > texture.getWidth()
                    || entry.y + entry.height > texture.getHeight()) {
                throw new IllegalStateException("Atlas entry is outside texture bounds: " + entry.name);
            }
        }
    }

    private static List<Path> findManifests(Path assetsRoot) throws IOException {
        List<Path> manifests = new ArrayList<Path>();
        try (Stream<Path> paths = Files.walk(assetsRoot)) {
            paths.filter(path -> path.getFileName().toString().equals(STRUCTURE_NAME))
                    .forEach(manifests::add);
        }
        Collections.sort(manifests);
        return manifests;
    }

    private static boolean hasSourceSprites(Path directory) throws IOException {
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory, "*.png")) {
            for (Path path : stream) {
                if (!path.getFileName().toString().equals(TEXTURE_NAME)) return true;
            }
        }
        return false;
    }

    private static BufferedImage readImage(Path path) throws IOException {
        BufferedImage image = ImageIO.read(path.toFile());
        if (image == null) throw new IOException("Unable to decode PNG: " + path);
        return image;
    }

    private static void assertSamePixels(BufferedImage expected, BufferedImage actual, Path path) {
        if (expected.getWidth() != actual.getWidth() || expected.getHeight() != actual.getHeight()) {
            throw new IllegalStateException("Atlas dimensions differ: " + path);
        }
        for (int y = 0; y < expected.getHeight(); y++) {
            for (int x = 0; x < expected.getWidth(); x++) {
                if (expected.getRGB(x, y) != actual.getRGB(x, y)) {
                    throw new IllegalStateException("Atlas pixels differ at " + x + "," + y + ": " + path);
                }
            }
        }
    }

    static final class AtlasManifest {
        final String compression;
        final int width;
        final List<AtlasEntry> entries;
        final String lineSeparator;

        AtlasManifest(String compression, int width, List<AtlasEntry> entries, String lineSeparator) {
            this.compression = compression;
            this.width = width;
            this.entries = entries;
            this.lineSeparator = lineSeparator;
        }

        static AtlasManifest read(Path path) throws IOException {
            String text = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
            String lineSeparator = text.contains("\r\n") ? "\r\n" : "\n";
            String[] splitLines = text.split("\\r?\\n");
            List<String> lines = new ArrayList<String>();
            Collections.addAll(lines, splitLines);
            if (lines.size() < 3 || !lines.get(0).startsWith("compression=") || !lines.get(1).startsWith("rows=")) {
                throw new IllegalStateException("Invalid atlas manifest: " + path);
            }
            String compression = lines.get(0).substring("compression=".length());
            int width = Integer.parseInt(lines.get(1).substring("rows=".length()));
            List<AtlasEntry> entries = new ArrayList<AtlasEntry>();
            for (int index = 2; index < lines.size(); index++) {
                if (!lines.get(index).trim().isEmpty()) entries.add(AtlasEntry.parse(lines.get(index)));
            }
            return new AtlasManifest(compression, width, entries, lineSeparator);
        }

        static AtlasManifest fromSprites(Path directory, String compression, int width) throws IOException {
            List<AtlasEntry> entries = new ArrayList<AtlasEntry>();
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory, "*.png")) {
                for (Path path : stream) {
                    String name = path.getFileName().toString();
                    if (TEXTURE_NAME.equals(name)) continue;
                    BufferedImage image = readImage(path);
                    entries.add(new AtlasEntry(name, 0, 0, image.getWidth(), image.getHeight()));
                }
            }
            entries.sort(Comparator.comparingInt((AtlasEntry entry) -> entry.height).reversed()
                    .thenComparing(entry -> entry.name));

            int x = 0;
            int y = 0;
            int rowHeight = 0;
            for (AtlasEntry entry : entries) {
                if (x + entry.width >= width) {
                    y += rowHeight + 1;
                    x = 0;
                    rowHeight = 0;
                }
                entry.x = x;
                entry.y = y;
                x += entry.width + 1;
                rowHeight = Math.max(rowHeight, entry.height);
            }
            return new AtlasManifest(compression, width, entries, "\n");
        }

        BufferedImage render(Path directory) throws IOException {
            int contentHeight = 1;
            for (AtlasEntry entry : entries) contentHeight = Math.max(contentHeight, entry.y + entry.height);
            int textureHeight = 16;
            while (textureHeight < contentHeight) textureHeight *= 2;
            BufferedImage result = new BufferedImage(width, textureHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = result.createGraphics();
            try {
                for (AtlasEntry entry : entries) {
                    BufferedImage image = readImage(directory.resolve(entry.name));
                    if (image.getWidth() != entry.width || image.getHeight() != entry.height) {
                        throw new IllegalStateException("Sprite dimensions changed without rebuilding layout: " + entry.name);
                    }
                    graphics.drawImage(image, entry.x, entry.y, null);
                }
            } finally {
                graphics.dispose();
            }
            return result;
        }

        String encode() {
            return encode("\n");
        }

        String encode(String lineSeparator) {
            StringBuilder builder = new StringBuilder();
            builder.append("compression=").append(compression).append(lineSeparator);
            builder.append("rows=").append(width).append(lineSeparator);
            for (AtlasEntry entry : entries) builder.append(entry).append(lineSeparator);
            return builder.toString();
        }
    }

    static final class AtlasEntry {
        final String name;
        int x;
        int y;
        final int width;
        final int height;

        AtlasEntry(String name, int x, int y, int width, int height) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        static AtlasEntry parse(String line) {
            int separator = line.indexOf('#');
            if (separator < 1) throw new IllegalArgumentException("Invalid atlas entry: " + line);
            String[] values = line.substring(separator + 1).trim().split("\\s+");
            if (values.length != 4) throw new IllegalArgumentException("Invalid atlas entry: " + line);
            return new AtlasEntry(line.substring(0, separator), Integer.parseInt(values[0]),
                    Integer.parseInt(values[1]), Integer.parseInt(values[2]), Integer.parseInt(values[3]));
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) return true;
            if (!(object instanceof AtlasEntry)) return false;
            AtlasEntry other = (AtlasEntry) object;
            return x == other.x && y == other.y && width == other.width && height == other.height
                    && name.equals(other.name);
        }

        @Override
        public int hashCode() {
            int result = name.hashCode();
            result = 31 * result + x;
            result = 31 * result + y;
            result = 31 * result + width;
            return 31 * result + height;
        }

        @Override
        public String toString() {
            return name + "#" + x + " " + y + " " + width + " " + height;
        }
    }
}
