package com.aof.weather;

import com.aof.weather.net.WeatherNet;
import com.aof.weather.storm.Director;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(WeatherMod.ID)
public final class WeatherMod {
    public static final String ID = "aof_weather";
    public static final Logger LOG = LoggerFactory.getLogger("AOF Weather");
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, ID);
    public static final RegistryObject<EntityType<TumbleweedEntity>> TUMBLEWEED = ENTITIES.register("tumbleweed",
            () -> EntityType.Builder.<TumbleweedEntity>of(TumbleweedEntity::new, MobCategory.MISC).sized(.7f, .7f).clientTrackingRange(8).updateInterval(2).build(ID + ":tumbleweed"));
    public static final RegistryObject<SoundEvent> WIND = sound("wind"), BLIZZARD = sound("blizzard"), SANDSTORM = sound("sandstorm"),
            TORNADO = sound("tornado"), GUST = sound("gust");

    private static RegistryObject<SoundEvent> sound(String n) { return SOUNDS.register(n, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, n))); }

    public WeatherMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus); SOUNDS.register(bus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, WeatherConfig.SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        WeatherNet.init();
        var f = MinecraftForge.EVENT_BUS;
        f.addListener((TickEvent.LevelTickEvent e) -> { if (e.phase == TickEvent.Phase.END && e.level instanceof ServerLevel s) Director.tick(s); });
        f.addListener((RegisterCommandsEvent e) -> WeatherCommand.register(e.getDispatcher()));
        f.addListener((PlayerEvent.PlayerLoggedInEvent e) -> resend(e.getEntity()));
        f.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> resend(e.getEntity()));
        f.addListener((PlayerEvent.PlayerRespawnEvent e) -> resend(e.getEntity()));
        f.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> Director.forget(e.getEntity().getUUID()));
        f.addListener((LivingFallEvent e) -> {                       // a tornado's throw is meant to scare you, not kill you
            if (e.getEntity() instanceof ServerPlayer p && Director.thrown(p, p.level().getGameTime()))
                e.setDamageMultiplier(e.getDamageMultiplier() * (float) (double) WeatherConfig.FALL_DAMAGE_AFTER_THROW.get());
        });
        if (FMLEnvironment.dist.isClient()) com.aof.weather.client.ClientSetup.init(bus);
    }
    private static void resend(net.minecraft.world.entity.player.Player p) {
        if (p instanceof ServerPlayer sp && sp.level() instanceof ServerLevel l && Director.hasWeather(l))
            WeatherNet.send(sp, Director.sync(com.aof.weather.storm.WeatherData.get(l), sp, l.getGameTime()));
        else if (p instanceof ServerPlayer sp) WeatherNet.send(sp, new WeatherNet.Sync(0, 0, 0, 0, java.util.List.of()));
    }
}
