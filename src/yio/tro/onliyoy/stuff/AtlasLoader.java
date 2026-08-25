package yio.tro.onliyoy.stuff;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.HashMap;

public class AtlasLoader {

    String srcName, txtFileName;
    public TextureRegion atlasRegion;
    boolean antialias;
    HashMap<String, RectangleYio> mapMetrics;
    int rows;


    public AtlasLoader(String folderPath, boolean antialias) {
        this(folderPath + "atlas_texture.png", folderPath + "atlas_structure.txt", antialias);
    }


    public AtlasLoader(String srcName, String txtFileName, boolean antialias) {
        this.srcName = srcName;
        this.txtFileName = txtFileName;
        this.antialias = antialias;
        mapMetrics = new HashMap<>();
        loadEverything();
    }


    protected void loadEverything() {
        atlasRegion = GraphicsYio.loadTextureRegion(srcName, antialias);
        FileHandle fileHandle = Gdx.files.internal(txtFileName);
        AtlasStructure atlasStructure = parseStructure(fileHandle.readString());
        rows = atlasStructure.rows;
        mapMetrics = atlasStructure.mapMetrics;
    }


    static AtlasStructure parseStructure(String source) {
        if (source == null) throw new IllegalArgumentException("Atlas structure is null");

        HashMap<String, RectangleYio> metrics = new HashMap<>();
        Integer parsedRows = null;
        String[] lines = source.split("\\r?\\n");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.isEmpty() || line.startsWith("compression=")) continue;

            if (line.startsWith("rows=")) {
                if (parsedRows != null) {
                    throw malformed(i, "duplicate rows declaration");
                }
                parsedRows = parsePositiveInteger(line.substring("rows=".length()), i, "rows");
                continue;
            }

            int separatorIndex = line.indexOf('#');
            if (separatorIndex <= 0 || separatorIndex != line.lastIndexOf('#')) {
                throw malformed(i, "entry must contain one '#' after a non-empty sprite name");
            }

            String fileName = line.substring(0, separatorIndex);
            String[] values = line.substring(separatorIndex + 1).trim().split("\\s+");
            if (values.length != 4) {
                throw malformed(i, "entry must contain exactly four integers");
            }

            int x = parseNonNegativeInteger(values[0], i, "x");
            int y = parseNonNegativeInteger(values[1], i, "y");
            int width = parsePositiveInteger(values[2], i, "width");
            int height = parsePositiveInteger(values[3], i, "height");
            if (metrics.put(fileName, new RectangleYio(x, y, width, height)) != null) {
                throw malformed(i, "duplicate sprite name: " + fileName);
            }
        }

        if (parsedRows == null) {
            throw new IllegalArgumentException("Atlas structure is missing rows declaration");
        }
        return new AtlasStructure(parsedRows, metrics);
    }


    private static int parsePositiveInteger(String source, int lineIndex, String fieldName) {
        int value = parseNonNegativeInteger(source, lineIndex, fieldName);
        if (value == 0) throw malformed(lineIndex, fieldName + " must be positive");
        return value;
    }


    private static int parseNonNegativeInteger(String source, int lineIndex, String fieldName) {
        try {
            int value = Integer.parseInt(source);
            if (value < 0) throw malformed(lineIndex, fieldName + " must not be negative");
            return value;
        } catch (NumberFormatException e) {
            throw malformed(lineIndex, fieldName + " is not an integer: " + source);
        }
    }


    private static IllegalArgumentException malformed(int lineIndex, String problem) {
        return new IllegalArgumentException("Malformed atlas structure at line " + (lineIndex + 1) + ": " + problem);
    }


    static class AtlasStructure {

        final int rows;
        final HashMap<String, RectangleYio> mapMetrics;


        AtlasStructure(int rows, HashMap<String, RectangleYio> mapMetrics) {
            this.rows = rows;
            this.mapMetrics = mapMetrics;
        }
    }


    public TextureRegion getTexture(String fileName) {
        // atlas image size should be 2^n to avoid graphic bugs on android
        RectangleYio metrics = mapMetrics.get(fileName);
        return new TextureRegion(
                atlasRegion,
                (int) metrics.x,
                (int) metrics.y,
                (int) metrics.width,
                (int) metrics.height);
    }


    public void dispose() {
        atlasRegion.getTexture().dispose();
    }

}
