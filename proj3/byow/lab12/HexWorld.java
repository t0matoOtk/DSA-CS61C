package byow.lab12;

import byow.TileEngine.TERenderer;
import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;

import java.util.Random;

/**
 * Draws a world consisting of hexagonal regions.
 */
public class HexWorld {
    private static final long SEED = 2873123;
    private static final Random RANDOM = new Random(SEED);

    public static void main(String[] args) {
        final int hexSize = 5;
        Hexagon hex = new Hexagon(hexSize);
        int WIDTH = hex.width * 3 + hex.size * 2;
        int HEIGHT = 5 * hex.height;
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);
        TETile[][] world = new TETile[WIDTH][HEIGHT];
        for (int x = 0; x < WIDTH; x += 1) {
            for (int y = 0; y < HEIGHT; y += 1) {
                world[x][y] = Tileset.NOTHING;
            }
        }
        addHexagon(world, hexSize);
        ter.renderFrame(world);
    }


    public static void addHexagon(TETile[][] tiles, int s) {
        int HEIGHT = tiles[0].length;
        int WEIGHT = tiles.length;
        Hexagon hex = new Hexagon(s);
        int height = tiles[0].length;
        int width = tiles.length;

        int times = -1;
        int x = -1;
        int y = -1;
        for (int round = 0; round < 5; round++) {
            switch (round) {
                case 0:
                    times = 3;
                    x = 0;
                    y = 3 * hex.size - 1;
                    break;
                case 1:
                    times = 4;
                    x = 2 * hex.size - 1;
                    y = 2 * hex.size - 1;
                    break;
                case 2:
                    times = 5;
                    x = hex.width + hex.size;
                    y = hex.size - 1;
                    break;
                case 3:
                    times = 4;
                    x = hex.width + 3 * hex.size - 1;
                    y = 2 * hex.size - 1;
                    break;
                case 4:
                    times = 3;
                    x = 2 * hex.width + 2 * hex.size;
                    y = 3 * hex.size - 1;
                    break;
                default:
                    break;
            }

            for (int i = 0; i < times; i++) {
                hex.draw(tiles, x, y);
                y += hex.height;
            }
        }

    }

    private static TETile randomTile() {
        int tileNum = RANDOM.nextInt(6);
        switch (tileNum) {
            case 0:
                return Tileset.WATER;
            case 1:
                return Tileset.FLOWER;
            case 2:
                return Tileset.SAND;
            case 3:
                return Tileset.FLOOR;
            case 4:
                return Tileset.MOUNTAIN;
            case 5:
                return Tileset.TREE;
            default:
                return Tileset.GRASS;
        }
    }

    public static class Hexagon {
        private final int size;
        int width;
        int height;

        Hexagon(int size) {
            this.size = size;
            this.width = -2 + size * 3;
            this.height = size * 2;
        }

        public void draw(TETile[][] tiles, int xStart, int yStart) {
            int height = 2;
            int phrase1 = size - 1;
            int phrase2 = phrase1 + size - 1;
            int phrase3 = phrase2 + size;
            TETile tileStyle = randomTile();
            for (int i = 0; i < phrase3; i++) {
                for (int j = 0; j < height; j++) {
                    int x = xStart + i;
                    int y = yStart + j;
                    tiles[x][y] = tileStyle;
                }
                if (i < phrase1) {
                    yStart -= 1;
                    height += 2;
                } else if (i < phrase2) {
                    continue;
                } else {
                    yStart += 1;
                    height -= 2;
                }
            }
        }
    }
}