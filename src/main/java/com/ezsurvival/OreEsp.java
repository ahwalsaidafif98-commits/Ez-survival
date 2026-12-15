package com.ezsurvival;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OreEsp {
    private record Found(BlockPos pos, int color) {}
    private static List<Found> found = List.of();
    private static int timer;

    /** Warna kotak untuk ore ini, atau 0 kalau bukan ore / tidak dicentang. */
    private static int colorOf(BlockState s) {
        Config c = Config.INSTANCE;
        if (c.coal && s.isIn(BlockTags.COAL_ORES)) return 0xFF555555;
        if (c.iron && s.isIn(BlockTags.IRON_ORES)) return 0xFFD8AF93;
        if (c.copper && s.isIn(BlockTags.COPPER_ORES)) return 0xFFE77C56;
        if (c.gold && s.isIn(BlockTags.GOLD_ORES)) return 0xFFFFD700;
        if (c.redstone && s.isIn(BlockTags.REDSTONE_ORES)) return 0xFFFF2020;
        if (c.lapis && s.isIn(BlockTags.LAPIS_ORES)) return 0xFF2050FF;
        if (c.diamond && s.isIn(BlockTags.DIAMOND_ORES)) return 0xFF30F0F0;
        if (c.emerald && s.isIn(BlockTags.EMERALD_ORES)) return 0xFF20E060;
        if (c.quartz && s.isOf(Blocks.NETHER_QUARTZ_ORE)) return 0xFFFFFFFF;
        if (c.debris && s.isOf(Blocks.ANCIENT_DEBRIS)) return 0xFFB040FF;
        return 0;
    }

    public static void tick(MinecraftClient client) {
        if (!Config.INSTANCE.esp || client.world == null || client.player == null) {
            found = List.of();
            timer = 0;
            return;
        }
        if (timer-- > 0) return;
        timer = 20; // pindai ulang tiap 1 detik

        BlockPos center = client.player.getBlockPos();
        int r = Math.max(8, Math.min(64, Config.INSTANCE.radius));
        List<Found> result = new ArrayList<>();
        for (int cx = (center.getX() - r) >> 4; cx <= (center.getX() + r) >> 4; cx++) {
            for (int cz = (center.getZ() - r) >> 4; cz <= (center.getZ() + r) >> 4; cz++) {
                WorldChunk chunk = client.world.getChunkManager().getWorldChunk(cx, cz);
                if (chunk == null) continue;
                ChunkSection[] sections = chunk.getSectionArray();
                for (int i = 0; i < sections.length; i++) {
                    ChunkSection section = sections[i];
                    int baseY = (chunk.getBottomSectionCoord() + i) << 4;
                    if (baseY + 15 < center.getY() - r || baseY > center.getY() + r) continue;
                    if (section.isEmpty() || !section.hasAny(s -> colorOf(s) != 0)) continue;
                    for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) {
                        int color = colorOf(section.getBlockState(x, y, z));
                        if (color == 0) continue;
                        BlockPos pos = new BlockPos((cx << 4) + x, baseY + y, (cz << 4) + z);
                        if (pos.isWithinDistance(center, r)) result.add(new Found(pos, color));
                    }
                }
            }
        }
        result.sort(Comparator.comparingDouble(f -> f.pos().getSquaredDistance(center)));
        found = result.size() > 2000 ? new ArrayList<>(result.subList(0, 2000)) : result;
    }

    public static void render(WorldRenderContext context) {
        MatrixStack matrices = context.matrixStack();
        if (!Config.INSTANCE.esp || found.isEmpty() || matrices == null) return;

        Vec3d cam = context.camera().getPos();
        Matrix4f m = matrices.peek().getPositionMatrix();
        BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        for (Found f : found) {
            float x = (float) (f.pos().getX() - cam.x);
            float y = (float) (f.pos().getY() - cam.y);
            float z = (float) (f.pos().getZ() - cam.z);
            for (int a = 0; a <= 1; a++) {
                for (int b = 0; b <= 1; b++) {
                    line(buf, m, x, y + a, z + b, x + 1, y + a, z + b, f.color());
                    line(buf, m, x + a, y, z + b, x + a, y + 1, z + b, f.color());
                    line(buf, m, x + a, y + b, z, x + a, y + b, z + 1, f.color());
                }
            }
        }
        BuiltBuffer built = buf.endNullable();
        if (built == null) return;
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.disableDepthTest(); // supaya terlihat tembus blok
        BufferRenderer.drawWithGlobalProgram(built);
        RenderSystem.enableDepthTest();
    }

    private static void line(BufferBuilder buf, Matrix4f m, float x1, float y1, float z1,
                             float x2, float y2, float z2, int color) {
        buf.vertex(m, x1, y1, z1).color(color);
        buf.vertex(m, x2, y2, z2).color(color);
    }
}
