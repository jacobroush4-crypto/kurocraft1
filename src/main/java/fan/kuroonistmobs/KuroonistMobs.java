package fan.kuroonistmobs;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(value = KuroonistMobs.ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = KuroonistMobs.ID, value = Dist.CLIENT)
public class KuroonistMobs {
    public static final String ID = "kuroonistmobs";

    @SubscribeEvent
    @SuppressWarnings({"unchecked", "rawtypes"})
    static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (EntityType<?> type : event.getEntityTypes()) {
            String name = BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
            if (name.equals("armor_stand") || name.equals("mannequin") || name.equals("player")) continue;
            Object renderer = event.getRenderer((EntityType) type);
            if (renderer instanceof LivingEntityRenderer living) {
                living.addLayer(new SpikeLayer(living));
            }
        }
    }
}
