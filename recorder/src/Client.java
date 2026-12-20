import com.mojang.authlib.GameProfile;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.profiler.Profiler;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.util.BlockPos;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.MovementInputFromOptions;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.SaveHandlerMP;
import net.minecraft.world.storage.WorldInfo;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** As much of the 1.8.9 client as a moving player touches: no window, no server. */
final class Client {

    final GameSettings settings = new GameSettings();
    final List<Packet<?>> sent = new ArrayList<>();
    final EmptyWorld world = new EmptyWorld();
    final EntityPlayerSP player;
    final NetHandlerPlayClient handler;

    Client() throws ReflectiveOperationException {
        // its constructor opens a window
        Minecraft mc = (Minecraft) unsafe().allocateInstance(Minecraft.class);
        NetworkManager connection = new NetworkManager(EnumPacketDirection.CLIENTBOUND) {
            @Override public void sendPacket(Packet packet) { sent.add(packet); }
        };
        GameProfile profile = new GameProfile(new UUID(0, 1), "Recorder");
        handler = new NetHandlerPlayClient(mc, null, connection, profile);
        mc.gameSettings = settings;
        mc.playerController = new PlayerControllerMP(mc, handler);
        player = new EntityPlayerSP(mc, world, handler, new StatFileWriter());
        player.movementInput = new MovementInputFromOptions(settings);
        mc.thePlayer = player;
        set(Minecraft.class, "renderViewEntity", mc, player);
        set(Minecraft.class, "theMinecraft", null, mc);
        set(Minecraft.class, "mcThread", mc, Thread.currentThread());
        set(NetHandlerPlayClient.class, "doneLoadingTerrain", handler, true);
        mc.playerController.setGameType(WorldSettings.GameType.SURVIVAL);
    }

    static IBlockState state(String name, int meta) {
        Block block = Block.getBlockFromName(name);
        if (block == null) throw new IllegalArgumentException("no 1.8 block " + name);
        return block.getStateFromMeta(meta);
    }

    private static void set(Class<?> type, String name, Object on, Object value) throws ReflectiveOperationException {
        Field field = type.getDeclaredField(name);
        field.setAccessible(true);
        field.set(on, value);
    }

    private static sun.misc.Unsafe unsafe() throws ReflectiveOperationException {
        Field field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        return (sun.misc.Unsafe) field.get(null);
    }

    static final class EmptyWorld extends World {

        EmptyWorld() {
            super(new SaveHandlerMP(), new WorldInfo(new WorldSettings(0, WorldSettings.GameType.SURVIVAL, false, false, WorldType.FLAT), "recorder"),
                    new WorldProviderSurface(), new Profiler(), true);
            provider.registerWorld(this);
            chunkProvider = createChunkProvider();
        }

        /** Without telling the neighbors, so a state can stand anywhere. */
        void set(BlockPos pos, IBlockState state) { setBlockState(pos, state, 0); }

        // nothing here reads light, and a floor takes minutes to light
        @Override public boolean checkLightFor(EnumSkyBlock type, BlockPos pos) { return false; }

        @Override protected int getRenderDistanceChunks() { return 8; }

        @Override protected IChunkProvider createChunkProvider() { return new Chunks(this); }
    }

    private static final class Chunks implements IChunkProvider {

        private final World world;
        private final Map<Long, Chunk> chunks = new HashMap<>();

        Chunks(World world) { this.world = world; }

        @Override public boolean chunkExists(int x, int z) { return true; }

        @Override
        public Chunk provideChunk(int x, int z) {
            return chunks.computeIfAbsent((long) x << 32 | z & 0xFFFFFFFFL, key -> {
                Chunk chunk = new Chunk(world, x, z);
                chunk.setChunkLoaded(true);
                return chunk;
            });
        }

        @Override public Chunk provideChunk(BlockPos pos) { return provideChunk(pos.getX() >> 4, pos.getZ() >> 4); }
        @Override public void populate(IChunkProvider provider, int x, int z) {}
        @Override public boolean populateChunk(IChunkProvider provider, Chunk chunk, int x, int z) { return false; }
        @Override public boolean saveChunks(boolean all, IProgressUpdate progress) { return true; }
        @Override public boolean unloadQueuedChunks() { return false; }
        @Override public boolean canSave() { return false; }
        @Override public String makeString() { return "recorder"; }
        @Override public List<BiomeGenBase.SpawnListEntry> getPossibleCreatures(EnumCreatureType type, BlockPos pos) { return List.of(); }
        @Override public BlockPos getStrongholdGen(World world, String name, BlockPos pos) { return null; }
        @Override public int getLoadedChunkCount() { return chunks.size(); }
        @Override public void recreateStructures(Chunk chunk, int x, int z) {}
        @Override public void saveExtraData() {}
    }
}
