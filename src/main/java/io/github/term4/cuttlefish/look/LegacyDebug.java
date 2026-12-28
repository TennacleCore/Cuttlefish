package io.github.term4.cuttlefish.look;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.mixin.look.ParticlesAccessor;
import io.github.term4.cuttlefish.screen.RulesEntry;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;
//? if >=26.2 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 1.8's and 1.7's F3 lines, from today's game state. */
public final class LegacyDebug {

    private static final int LINE = 9, BACKGROUND = 0x90505050, TEXT = 0xFFE0E0E0, WHITE = 0xFFFFFFFF, MB = 1024 * 1024;
    private static final String[] FACINGS = {"SOUTH", "WEST", "NORTH", "EAST"};

    private record Row(int y, String text, int color) {}

    private LegacyDebug() {}

    public static boolean on() {
        return !Setting.DEBUG_SCREEN.value().equals("modern") && Minecraft.getInstance().debugEntries.isOverlayVisible();
    }

    //? if >=26.2 {
    public static void draw(GuiGraphicsExtractor graphics, boolean left, @Nullable ServerLevel server, @Nullable LevelChunk serverChunk) {
    //?} else {
    /*public static void draw(GuiGraphics graphics, boolean left, @Nullable ServerLevel server, @Nullable LevelChunk serverChunk) {
    *///?}
        Font font = Minecraft.getInstance().font;
        boolean old = ScreenLooks.flatDebug();
        List<Row> rows = old ? (left ? left17() : right17()) : stacked(left ? left(server, serverChunk) : right());
        int width = (int) (graphics.guiWidth() / graphics.pose().m00());
        for (int pass = old ? 1 : 0; pass < 2; pass++) {
            for (Row row : rows) {
                if (row.text().isEmpty()) continue;
                int w = font.width(row.text()), x = left ? 2 : width - 2 - w;
                if (pass == 0) graphics.fill(x - 1, row.y() - 1, x + w + 1, row.y() + LINE - 1, BACKGROUND);
                //? if >=26.2 {
                else graphics.text(font, row.text(), x, row.y(), row.color(), old);
                //?} else {
                /*else graphics.drawString(font, row.text(), x, row.y(), row.color(), old);
                *///?}
            }
        }
    }

    private static List<Row> stacked(List<String> lines) {
        List<Row> rows = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) rows.add(new Row(2 + LINE * i, lines.get(i), TEXT));
        return rows;
    }

    // 1.7 spaces its first five rows 10 apart and the position rows 8 apart from y 64
    private static List<Row> left17() {
        Minecraft client = Minecraft.getInstance();
        Entity eye = client.getCameraEntity();
        ClientLevel level = client.level;
        List<Row> rows = new ArrayList<>();
        rows.add(new Row(2, "Minecraft " + SharedConstants.getCurrentVersion().name() + " (" + client.getFps() + " fps)", WHITE));
        if (eye == null || level == null) return rows;
        String sections = sections(client), entities = entities(client);
        if (sections != null) rows.add(new Row(12, sections, WHITE));
        if (entities != null) rows.add(new Row(22, entities, WHITE));
        rows.add(new Row(32, particles(client, level), WHITE));
        rows.add(new Row(42, "MultiplayerChunkCache: " + level.getChunkSource().gatherStats(), WHITE));
        int bottom = 42;
        if (!client.showOnlyReducedInfo()) {
            BlockPos pos = eye.blockPosition();
            int x = pos.getX(), z = pos.getZ();
            rows.add(new Row(64, String.format(Locale.ROOT, "x: %.5f (%d) // c: %d (%d)", eye.getX(), x, x >> 4, x & 15), TEXT));
            rows.add(new Row(72, String.format(Locale.ROOT, "y: %.3f (feet pos, %.3f eyes pos)", eye.getBoundingBox().minY, eye.getEyeY()), TEXT));
            rows.add(new Row(80, String.format(Locale.ROOT, "z: %.5f (%d) // c: %d (%d)", eye.getZ(), z, z >> 4, z & 15), TEXT));
            int facing = Mth.floor(eye.getYRot() * 4 / 360 + 0.5) & 3;
            rows.add(new Row(88, "f: " + facing + " (" + FACINGS[facing] + ") / " + Mth.wrapDegrees(eye.getYRot()), TEXT));
            if (level.isLoaded(pos)) {
                rows.add(new Row(96, "lc: " + (topSection(level.getChunkAt(pos)) + 15) + " b: " + biome(level, pos)
                    + " bl: " + level.getBrightness(LightLayer.BLOCK, pos) + " sl: " + level.getBrightness(LightLayer.SKY, pos)
                    + " rl: " + level.getChunkSource().getLightEngine().getRawBrightness(pos, 0), TEXT));
            }
            if (client.player != null) {
                var abilities = client.player.getAbilities();
                rows.add(new Row(104, String.format(Locale.ROOT, "ws: %.3f, fs: %.3f, g: %b, fl: %d", abilities.getWalkingSpeed(), abilities.getFlyingSpeed(),
                    client.player.onGround(), level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z)), TEXT));
            }
            bottom = 104;
        }
        if (rulesShown(client)) {
            List<String> rules = RulesEntry.shown();
            for (int i = 0; i < rules.size(); i++) rows.add(new Row(bottom + 18 + 10 * i, rules.get(i), TEXT));
        }
        return rows;
    }

    private static List<Row> right17() {
        Runtime runtime = Runtime.getRuntime();
        long max = runtime.maxMemory(), total = runtime.totalMemory(), used = total - runtime.freeMemory();
        return List.of(
            new Row(2, "Used memory: " + used * 100 / max + "% (" + used / MB + "MB) of " + max / MB + "MB", TEXT),
            new Row(12, "Allocated memory: " + total * 100 / max + "% (" + total / MB + "MB)", TEXT));
    }

    private static List<String> left(@Nullable ServerLevel server, @Nullable LevelChunk serverChunk) {
        Minecraft client = Minecraft.getInstance();
        Entity eye = client.getCameraEntity();
        ClientLevel level = client.level;
        List<String> lines = new ArrayList<>();
        lines.add("Minecraft " + SharedConstants.getCurrentVersion().name() + " (" + client.getLaunchedVersion() + "/" + ClientBrandRetriever.getClientModName() + ")");
        int limit = client.getFramerateLimitTracker().getFramerateLimit();
        lines.add(client.getFps() + " fps T: " + (limit == 260 ? "inf" : limit) + (client.options.enableVsync().get() ? " vsync" : ""));
        if (eye == null || level == null) return lines;
        addIfPresent(lines, sections(client));
        addIfPresent(lines, entities(client));
        lines.add(particles(client, level));
        lines.add("MultiplayerChunkCache: " + level.getChunkSource().gatherStats());
        lines.add("");
        BlockPos pos = eye.blockPosition();
        if (client.showOnlyReducedInfo()) {
            lines.add(String.format(Locale.ROOT, "Chunk-relative: %d %d %d", pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15));
        } else {
            lines.add(String.format(Locale.ROOT, "XYZ: %.3f / %.5f / %.3f", eye.getX(), eye.getBoundingBox().minY, eye.getZ()));
            lines.add(String.format(Locale.ROOT, "Block: %d %d %d", pos.getX(), pos.getY(), pos.getZ()));
            lines.add(String.format(Locale.ROOT, "Chunk: %d %d %d in %d %d %d", pos.getX() & 15, pos.getY() & 15, pos.getZ() & 15, pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4));
            Direction facing = eye.getDirection();
            String towards = (facing.getAxisDirection() == Direction.AxisDirection.POSITIVE ? "positive " : "negative ") + facing.getAxis().getName().toUpperCase(Locale.ROOT);
            lines.add(String.format(Locale.ROOT, "Facing: %s (Towards %s) (%.1f / %.1f)", facing.getName(), towards, Mth.wrapDegrees(eye.getYRot()), Mth.wrapDegrees(eye.getXRot())));
            if (level.isLoaded(pos) && level.isInsideBuildHeight(pos.getY())) {
                lines.add("Biome: " + biome(level, pos));
                lines.add("Light: " + level.getChunkSource().getLightEngine().getRawBrightness(pos, 0) + " (" + level.getBrightness(LightLayer.SKY, pos) + " sky, " + level.getBrightness(LightLayer.BLOCK, pos) + " block)");
                if (server != null && serverChunk != null) lines.add(difficulty(server, serverChunk, pos));
            }
            if (client.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
                BlockPos at = hit.getBlockPos();
                lines.add(String.format(Locale.ROOT, "Looking at: %d %d %d", at.getX(), at.getY(), at.getZ()));
            }
        }
        if (rulesShown(client)) {
            lines.add("");
            lines.addAll(RulesEntry.shown());
        }
        return lines;
    }

    private static List<String> right() {
        Minecraft client = Minecraft.getInstance();
        Runtime runtime = Runtime.getRuntime();
        long max = runtime.maxMemory(), total = runtime.totalMemory(), used = total - runtime.freeMemory();
        List<String> lines = new ArrayList<>();
        lines.add("Java: " + System.getProperty("java.version") + " " + (System.getProperty("os.arch", "").contains("64") ? 64 : 32) + "bit");
        lines.add(String.format(Locale.ROOT, "Mem: % 2d%% %03d/%03dMB", used * 100 / max, used / MB, max / MB));
        lines.add(String.format(Locale.ROOT, "Allocated: % 2d%% %03dMB", total * 100 / max, total / MB));
        lines.add("");
        lines.add("CPU: " + Cpu.NAME);
        lines.add("");
        //? if >=26.2 {
        var gpu = RenderSystem.getDevice().getDeviceInfo();
        lines.add("Display: " + client.getWindow().getWidth() + "x" + client.getWindow().getHeight() + " (" + gpu.vendorName() + ")");
        lines.add(gpu.name());
        lines.add(gpu.driverInfo());
        //?} else {
        /*var gpu = RenderSystem.getDevice();
        lines.add("Display: " + client.getWindow().getWidth() + "x" + client.getWindow().getHeight() + " (" + gpu.getVendor() + ")");
        lines.add(gpu.getRenderer());
        lines.add(gpu.getVersion());
        *///?}
        if (!client.showOnlyReducedInfo() && client.level != null && client.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockState state = client.level.getBlockState(hit.getBlockPos());
            lines.add("");
            lines.add(String.valueOf(BuiltInRegistries.BLOCK.getKey(state.getBlock())));
            for (Property<?> property : state.getProperties()) lines.add(property.getName() + ": " + value(state, property));
        }
        return lines;
    }

    private static <T extends Comparable<T>> String value(BlockState state, Property<T> property) {
        T value = state.getValue(property);
        if (value instanceof Boolean on) return (on ? ChatFormatting.GREEN : ChatFormatting.RED) + property.getName(value);
        return property.getName(value);
    }

    private static String difficulty(ServerLevel server, LevelChunk chunk, BlockPos pos) {
        //? if >=26.2 {
        long time = server.getOverworldClockTime();
        //?} else {
        /*long time = server.getDayTime();
        *///?}
        DifficultyInstance local = new DifficultyInstance(server.getDifficulty(), time, chunk.getInhabitedTime(), server.getMoonBrightness(pos));
        return String.format(Locale.ROOT, "Local Difficulty: %.2f (Day %d)", local.getEffectiveDifficulty(), time / 24000L);
    }

    private static @Nullable String sections(Minecraft client) {
        //? if >=26.4 {
        var view = client.levelExtractor;
        return String.format(Locale.ROOT, "C: %d/%d D: %d", view.countRenderedSections(), (int) view.totalSections(), (int) view.lastViewDistance());
        //?} else if >=26.2 {
        /*return client.levelExtractor.sectionStatistics();
        *///?} else {
        /*return client.levelRenderer.getSectionStatistics();
        *///?}
    }

    private static @Nullable String entities(Minecraft client) {
        //? if >=26.4 {
        return "E: " + client.levelExtractor.getRenderedEntityCount() + "/" + client.levelExtractor.getTotalEntityCount();
        //?} else if >=26.2 {
        /*return client.levelExtractor.entityStatistics();
        *///?} else {
        /*return client.levelRenderer.getEntityStatistics();
        *///?}
    }

    private static boolean rulesShown(Minecraft client) {
        //? if >=26.4 {
        return client.debugEntries.getCurrentlyEnabled().stream().anyMatch(key -> key.identifier().equals(RulesEntry.ID));
        //?} else {
        /*return client.debugEntries.getCurrentlyEnabled().contains(RulesEntry.ID);
        *///?}
    }

    private static String particles(Minecraft client, ClientLevel level) {
        int particles = ((ParticlesAccessor) client.particleEngine).cuttlefish$groups().values().stream().mapToInt(ParticleGroup::size).sum();
        return "P: " + particles + ". T: All: " + level.getEntityCount();
    }

    private static int topSection(LevelChunk chunk) {
        int index = chunk.getHighestFilledSectionIndex();
        return index < 0 ? chunk.getMinY() : SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(index));
    }

    private static String biome(ClientLevel level, BlockPos pos) {
        return level.getBiome(pos).unwrapKey()
            .map(biome -> Component.translatable("biome." + biome.identifier().getNamespace() + "." + biome.identifier().getPath()).getString())
            .orElse("Unknown");
    }

    private static void addIfPresent(List<String> lines, @Nullable String line) {
        if (line != null) lines.add(line);
    }

    private static final class Cpu {
        static final String NAME = name();

        private static String name() {
            //? if >=26.4 {
            try {
                var cpu = oshi.spi.SystemInfoFactory.create().getHardware().getProcessor();
                return (cpu.getLogicalProcessorCount() + "x " + cpu.getProcessorIdentifier().getName()).replaceAll("\\s+", " ");
            } catch (Throwable unavailable) {
                return "<unknown>";
            }
            //?} else if >=26.3 {
            /*try {
                var cpu = new oshi.SystemInfo().getHardware().getProcessor();
                return (cpu.getLogicalProcessorCount() + "x " + cpu.getProcessorIdentifier().getName()).replaceAll("\\s+", " ");
            } catch (Throwable unavailable) {
                return "<unknown>";
            }
            *///?} else {
            /*return com.mojang.blaze3d.platform.GLX._getCpuInfo();
            *///?}
        }
    }
}
