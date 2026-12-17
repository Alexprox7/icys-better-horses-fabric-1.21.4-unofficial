package icy.betterhorses.test;

import icy.betterhorses.net.BhConfig;
import icy.betterhorses.net.BhFeature;
import icy.betterhorses.net.IHorseData;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.CameraType;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Function;

/**
 * TEST-ONLY. Automatic test in a fresh world: every check prints "BH-TEST PASS/FAIL". Screenshots (run folder
 * "screenshots") are checked by hand. -Dbh.test.only=<section prefix> runs only matching sections.
 */
public class BhClientGameTest implements FabricClientGameTest {
    private static final Logger LOG = LoggerFactory.getLogger("BH-TEST");
    private static final String NS = "icys-better-horses";
    private static final String ONLY = System.getProperty("bh.test.only");
    private static final String[] BREEDS = {"icelandic", "friesian", "appaloosa", "thoroughbred", "american_paint",
            "andalusian", "mustang", "quarter", "arabian", "morgan", "percheron", "shire", "belgian", "clydesdale",
            "haflinger"};
    private final List<String> failures = new ArrayList<>();
    private int y;

    private void check(boolean ok, String what) {
        LOG.info("BH-TEST {}: {}", ok ? "PASS" : "FAIL", what);
        if (!ok) failures.add(what);
    }

    private static String f(String fmt, Object... args) {
        return String.format(Locale.ROOT, fmt, args);
    }

    private static boolean cmd(TestServerContext server, String command) {
        return server.computeOnServer(s -> {
            boolean[] ok = {false};
            CommandSource logSource = new CommandSource() {
                @Override public void sendSystemMessage(Component c) { LOG.info("BH-TEST cmd> {}", c.getString()); }
                @Override public boolean acceptsSuccess() { return true; }
                @Override public boolean acceptsFailure() { return true; }
                @Override public boolean shouldInformAdmins() { return false; }
            };
            CommandSourceStack source = s.createCommandSourceStack().withSource(logSource).withPermission(4)
                    .withCallback((success, result) -> ok[0] = success);
            s.getCommands().performPrefixedCommand(source, command);
            return ok[0];
        });
    }

    private static <T> T on(TestServerContext server, Function<MinecraftServer, T> fn) {
        return server.computeOnServer(fn::apply);
    }

    private static ServerPlayer player(MinecraftServer s) {
        return s.getPlayerList().getPlayers().get(0);
    }

    private void section(String name, Runnable body) {
        if (ONLY != null && !name.startsWith(ONLY)) return;
        LOG.info("BH-TEST ---- {}", name);
        try {
            body.run();
        } catch (Throwable t) {
            LOG.error("BH-TEST section {} threw", name, t);
            check(false, name + " senza eccezioni (" + t + ")");
        }
    }

    private static void waitChunks(TestSingleplayerContext sp) {
        try { sp.getClientWorld().waitForChunksRender(1200); }
        catch (AssertionError e) { LOG.info("BH-TEST chunk render check timed out (modded renderer), continuing"); }
    }

    @Override
    public void runTest(ClientGameTestContext ctx) {
        try (TestSingleplayerContext sp = ctx.worldBuilder().create()) {
            waitChunks(sp);
            TestServerContext server = sp.getServer();
            cmd(server, "gamerule doDaylightCycle false");
            cmd(server, "gamerule doWeatherCycle false");
            cmd(server, "gamerule doMobSpawning false");
            cmd(server, "time set noon");
            cmd(server, "gamemode creative @a");
            cmd(server, "tp @a 0.5 100 0.5");
            for (int i = 0; i < 1200 && !on(server, s -> s.overworld().isPositionEntityTicking(BlockPos.ZERO)
                    && s.overworld().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.ZERO).getY() > s.overworld().getMinY()); i++) ctx.waitTick();
            y = on(server, s -> s.overworld().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.ZERO).getY()) + 1;
            // own arena: stone floor, clear air (in the modpack world 0,0 may be ocean or forest)
            cmd(server, f("fill -30 %d -30 30 %d 30 stone", y - 1, y - 1));
            cmd(server, f("fill -30 %d -30 30 %d 30 air", y, y + 10));
            cmd(server, f("tp @p 0.5 %d 0.5 0 0", y));
            ctx.waitTicks(20);
            LOG.info("BH-TEST arena y {}", y);

            section("registri", () -> registries(server));
            section("razze", () -> breeds(ctx, server));
            section("conversione", () -> conversion(ctx, server));
            section("cavalcare", () -> riding(ctx, server));
            section("calcio", () -> kick(ctx, server));
            section("acqua", () -> water(ctx, server));
            if (FabricLoader.getInstance().isModLoaded("powerkeys")) section("powerkeys", () -> powerKeys(ctx, server));
        }
        LOG.info("BH-TEST SUMMARY: {} failures {}", failures.size(), failures);
    }

    private void clear(TestServerContext server) {
        on(server, s -> {
            s.overworld().getEntities((Entity) null, new AABB(-60, y - 20, -60, 60, y + 40, 60),
                    e -> !(e instanceof ServerPlayer)).forEach(Entity::discard);
            player(s).stopRiding();
            return null;
        });
    }

    private void registries(TestServerContext server) {
        for (String b : BREEDS) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(NS, b + "_horse");
            check(BuiltInRegistries.ENTITY_TYPE.containsKey(id), "tipo di entita " + id);
        }
        int recipes = on(server, s -> (int) s.getRecipeManager().getRecipes().stream()
                .filter(r -> r.id().location().getNamespace().equals(NS)).count());
        boolean book = FabricLoader.getInstance().isModLoaded("modonomicon");
        check(recipes >= (book ? 8 : 7), "ricette caricate: " + recipes);
        if (FabricLoader.getInstance().isModLoaded("powerkeys")) {
            TagKey<EntityType<?>> nativeMounts = TagKey.create(Registries.ENTITY_TYPE,
                    ResourceLocation.fromNamespaceAndPath("powerkeys", "native_mounts"));
            for (String b : BREEDS) {
                EntityType<?> t = BuiltInRegistries.ENTITY_TYPE.getValue(ResourceLocation.fromNamespaceAndPath(NS, b + "_horse"));
                check(t.is(nativeMounts), "powerkeys:native_mounts contiene " + b);
            }
        }
    }

    private void breeds(ClientGameTestContext ctx, TestServerContext server) {
        clear(server);
        cmd(server, f("tp @p 0.5 %d -14.5 0 0", y + 3));
        for (int i = 0; i < BREEDS.length; i++) {
            int x = -21 + i * 3;
            check(cmd(server, f("summon %s:%s_horse %d %d 0 {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]}", NS, BREEDS[i], x, y)),
                    "summon " + BREEDS[i]);
        }
        ctx.waitTicks(60);
        for (String b : BREEDS) {
            boolean alive = on(server, s -> !s.overworld().getEntitiesOfClass(AbstractHorse.class, new AABB(-30, y - 2, -3, 30, y + 5, 3),
                    e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals(b + "_horse") && e.isAlive()).isEmpty());
            check(alive, "razza viva dopo 3 s: " + b);
        }
        ctx.takeScreenshot("bh-razze");
    }

    private AbstractHorse byUuid(TestServerContext server, UUID id) {
        return on(server, s -> s.overworld().getEntity(id) instanceof AbstractHorse h && h.isAlive() ? h : null);
    }

    private void conversion(ClientGameTestContext ctx, TestServerContext server) {
        clear(server);
        cmd(server, f("tp @p 0.5 %d -8.5 0 0", y));
        cmd(server, f("summon minecraft:horse 0.5 %d 0.5 {PersistenceRequired:1b}", y));
        cmd(server, f("summon minecraft:horse 4.5 %d 0.5 {PersistenceRequired:1b,Tags:[\"pk_special_mount\"],"
                + "attributes:[{id:\"minecraft:max_health\",base:60d},{id:\"minecraft:movement_speed\",base:0.8d},"
                + "{id:\"minecraft:jump_strength\",base:1.0d}],Health:60f}", y));
        // UUIDs are read right after summoning, before the first tick can convert them
        List<UUID> ids = on(server, s -> s.overworld().getEntitiesOfClass(AbstractHorse.class, new AABB(-2, y - 1, -2, 7, y + 4, 3))
                .stream().sorted((a, b) -> Double.compare(a.getX(), b.getX())).map(Entity::getUUID).toList());
        check(ids.size() == 2, "due cavalli vanilla evocati (" + ids.size() + ")");
        if (ids.size() != 2) return;
        ctx.waitTicks(40);
        AbstractHorse plain = byUuid(server, ids.get(0));
        AbstractHorse special = byUuid(server, ids.get(1));
        check(plain != null && BuiltInRegistries.ENTITY_TYPE.getKey(plain.getType()).getNamespace().equals(NS),
                "cavallo vanilla convertito in razza, stesso UUID (" + (plain == null ? "assente" : plain.getType()) + ")");
        check(special != null && BuiltInRegistries.ENTITY_TYPE.getKey(special.getType()).getNamespace().equals(NS),
                "cavallo speciale PowerKeys convertito, stesso UUID");
        if (special != null) {
            double hp = special.getAttributeBaseValue(Attributes.MAX_HEALTH);
            double speed = special.getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
            double jump = special.getAttributeBaseValue(Attributes.JUMP_STRENGTH);
            check(Math.abs(hp - 60) < 1e-6 && Math.abs(speed - 0.8) < 1e-6 && Math.abs(jump - 1.0) < 1e-6,
                    f("cavallo speciale conserva le statistiche (salute %.1f, velocita %.3f, salto %.3f)", hp, speed, jump));
            check(special.getTags().contains("pk_special_mount") && special.getHealth() > 59, "tag pk_special_mount e salute piena");
        }
    }

    /** Summons a tamed, saddled breed owned by the player and puts the player on it. */
    private AbstractHorse mount(ClientGameTestContext ctx, TestServerContext server, String breed, double x, double yy, double z) {
        cmd(server, f("tp @p %.1f %.1f %.1f 0 0", x, yy, z - 2));
        cmd(server, f("summon %s:%s_horse %.1f %.1f %.1f {PersistenceRequired:1b,Rotation:[0f,0f]}", NS, breed, x, yy, z));
        ctx.waitTicks(5);
        AbstractHorse horse = on(server, s -> {
            ServerPlayer p = player(s);
            AbstractHorse h = s.overworld().getEntitiesOfClass(AbstractHorse.class, new AABB(x - 2, yy - 3, z - 2, x + 2, yy + 3, z + 2)).stream().findFirst().orElse(null);
            if (h == null) return null;
            h.tameWithName(p);
            h.equipSaddle(new ItemStack(Items.SADDLE), SoundSource.NEUTRAL);
            p.startRiding(h, true);
            return h;
        });
        ctx.waitTicks(10);
        ctx.runOnClient(mc -> { mc.player.setYRot(0); mc.player.setXRot(0); });
        return horse;
    }

    private void riding(ClientGameTestContext ctx, TestServerContext server) {
        clear(server);
        cmd(server, "gamemode survival @a");
        AbstractHorse horse = mount(ctx, server, "thoroughbred", 0.5, y, -20.5);
        check(horse != null, "cavallo evocato");
        if (horse == null) return;
        boolean controls = on(server, s -> horse.getControllingPassenger() == player(s));
        check(controls, "il giocatore guida il cavallo (sella vanilla)");
        Vec3 start = on(server, s -> horse.position());
        ctx.getInput().holdKey(o -> o.keyUp);
        ctx.waitTicks(60);
        ctx.getInput().releaseKey(o -> o.keyUp);
        double moved = on(server, s -> horse.position().distanceTo(start));
        check(moved > 3, f("avanti per 3 s: %.1f blocchi", moved));
        ctx.runOnClient(mc -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK));
        ctx.waitTicks(5);
        ctx.takeScreenshot("bh-in-sella");
        ctx.runOnClient(mc -> mc.options.setCameraType(CameraType.FIRST_PERSON));
        cmd(server, "gamemode creative @a");
    }

    private void kick(ClientGameTestContext ctx, TestServerContext server) {
        clear(server);
        AbstractHorse horse = mount(ctx, server, "mustang", 0.5, y, 0.5);
        if (horse == null) { check(false, "cavallo evocato"); return; }
        cmd(server, "gamemode survival @a");
        // a zombie right behind the horse hits it: Icy's horse kicks back
        Zombie zombie = on(server, s -> {
            ServerLevel level = s.overworld();
            Zombie z = EntityType.ZOMBIE.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            Vec3 back = horse.position().subtract(horse.getLookAngle().multiply(1, 0, 1).normalize().scale(1.6));
            z.moveTo(back.x, horse.getY(), back.z, 0, 0);
            z.setNoAi(true);
            z.setPersistenceRequired();
            level.addFreshEntity(z);
            return z;
        });
        ctx.waitTicks(5);
        float before = on(server, s -> zombie.getHealth());
        on(server, s -> horse.hurtServer(s.overworld(), s.overworld().damageSources().mobAttack(zombie), 1.0F));
        ctx.waitTicks(10);
        int kickTicks = on(server, s -> IHorseData.of(horse).bh_getKickTicks());
        float after = on(server, s -> zombie.isAlive() ? zombie.getHealth() : 0F);
        check(after < before, f("calcio al nemico dietro con cavaliere in sella: salute zombie %.1f -> %.1f (kickTicks %d)", before, after, kickTicks));
        cmd(server, "gamemode creative @a");
    }

    private double swim(ClientGameTestContext ctx, TestServerContext server, boolean icy, boolean jump) {
        clear(server);
        BhConfig.setOwnFeature(BhFeature.ICY_SWIMMING, icy);
        // start on the bank and walk in, as a player does
        AbstractHorse horse = mount(ctx, server, "arabian", 0.5, y + 3, -26.5); // bank top = water surface
        if (horse == null) return -1;
        // same stats in every run: breeds roll random speed and jump
        on(server, s -> { horse.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.25);
            horse.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(0.7); return null; });
        ctx.getInput().holdKey(o -> o.keyUp);
        if (jump) ctx.getInput().holdKey(o -> o.keyJump);
        for (int i = 0; i < 100 && !on(server, s -> horse.isInWater()); i++) ctx.waitTick();
        ctx.waitTicks(20); // past the splash
        Vec3 start = on(server, s -> horse.position());
        double minY = start.y;
        for (int i = 0; i < 100; i += 5) {
            ctx.waitTicks(5);
            minY = Math.min(minY, on(server, s -> horse.getY()));
        }
        LOG.info("BH-TEST acqua: in sella {}, in acqua {}, velocita {}", on(server, s -> horse.getControllingPassenger() == player(s)),
                on(server, s -> horse.isInWater()), on(server, s -> horse.getDeltaMovement().toString()));
        ctx.getInput().releaseKey(o -> o.keyUp);
        if (jump) ctx.getInput().releaseKey(o -> o.keyJump);
        Vec3 end = on(server, s -> horse.position());
        double dist = Math.hypot(end.x - start.x, end.z - start.z);
        LOG.info("BH-TEST acqua icy_swimming={} salto={}: {} blocchi in 5 s, y {} -> {} (min {}), superficie {}", icy, jump,
                f("%.1f", dist), f("%.2f", start.y), f("%.2f", end.y), f("%.2f", minY), y + 3);
        if (!icy && !jump) ctx.takeScreenshot("bh-acqua");
        return dist;
    }

    private void water(ClientGameTestContext ctx, TestServerContext server) {
        // pool 4 deep (floor y-2, water y-1..y+2: surface at y+3), 40 long, entered from the bank at z=-24
        cmd(server, f("fill -4 %d -24 5 %d 26 stone", y - 2, y - 2));
        cmd(server, f("fill -4 %d -24 5 %d 26 water", y - 1, y + 2));
        cmd(server, f("fill -4 %d -30 5 %d -25 stone", y - 1, y + 2));
        cmd(server, "gamemode survival @a");
        boolean before = BhFeature.ICY_SWIMMING.on();
        double modpack = swim(ctx, server, false, false);
        double modpackJump = swim(ctx, server, false, true);
        double icy = swim(ctx, server, true, false);
        double icyJump = swim(ctx, server, true, true);
        BhConfig.setOwnFeature(BhFeature.ICY_SWIMMING, before);
        check(modpack > 1 && icy > 1, f("il cavallo avanza in acqua (modpack %.1f, icy %.1f)", modpack, icy));
        // measured, not asserted: which mode is faster is author's call (log line "acqua icy_swimming=...")
        LOG.info("BH-TEST acqua confronto: modpack {}/{} con salto, icy {}/{}", f("%.1f", modpack), f("%.1f", modpackJump), f("%.1f", icy), f("%.1f", icyJump));
        cmd(server, f("fill -4 %d -30 5 %d 26 air", y, y + 2));
        cmd(server, f("fill -4 %d -30 5 %d 26 stone", y - 2, y - 1));
        cmd(server, "gamemode creative @a");
    }

    private void powerKeys(ClientGameTestContext ctx, TestServerContext server) {
        clear(server);
        AbstractHorse horse = mount(ctx, server, "friesian", 0.5, y, 10.5);
        if (horse == null) { check(false, "cavallo evocato"); return; }
        String universal = on(server, s -> {
            try {
                return String.valueOf(Class.forName("dev.powerkeys.Mounts").getMethod("isUniversalMount", Entity.class).invoke(null, horse));
            } catch (ReflectiveOperationException e) { return e.toString(); }
        });
        check(universal.equals("false"), "PowerKeys tratta la razza come cavallo nativo, non come cavalcatura universale (" + universal + ")");
        boolean controls = on(server, s -> horse.getControllingPassenger() == player(s));
        check(controls, "con PowerKeys il giocatore guida la razza");
    }
}
