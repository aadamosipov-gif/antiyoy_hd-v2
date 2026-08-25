package yio.tro.onliyoy.tools.atlas;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AtlasToolTest {

    @TempDir
    Path directory;

    @Test
    void generatesStableHeightThenNameLayoutAndPreservesManifestLineEndings() throws Exception {
        writeSprite("z.png", 2, 3, Color.RED);
        writeSprite("a.png", 2, 3, Color.GREEN);
        writeSprite("short.png", 3, 1, Color.BLUE);

        AtlasTool.AtlasManifest generated = AtlasTool.AtlasManifest.fromSprites(directory, "2.0", 8);
        String expected = "compression=2.0\nrows=8\na.png#0 0 2 3\nz.png#3 0 2 3\nshort.png#0 4 3 1\n";
        assertEquals(expected, generated.encode());

        String expectedCrLf = expected.replace("\n", "\r\n");
        Files.write(directory.resolve("atlas_structure.txt"), expectedCrLf.getBytes(StandardCharsets.UTF_8));
        ImageIO.write(generated.render(directory), "png", directory.resolve("atlas_texture.png").toFile());

        AtlasTool.verifyOrWrite(directory, true);
        String rebuilt = new String(Files.readAllBytes(directory.resolve("atlas_structure.txt")), StandardCharsets.UTF_8);
        assertEquals(expectedCrLf, rebuilt);

        AtlasTool.verifyOrWrite(directory, false);
        assertTrue(Files.size(directory.resolve("atlas_texture.png")) > 0);
    }

    private void writeSprite(String name, int width, int height, Color color) throws Exception {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) image.setRGB(x, y, color.getRGB());
        }
        ImageIO.write(image, "png", directory.resolve(name).toFile());
    }
}
