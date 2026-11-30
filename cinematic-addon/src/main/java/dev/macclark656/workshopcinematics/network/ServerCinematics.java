package dev.macclark656.workshopcinematics.network;

import dev.macclark656.workshopcinematics.WorkshopCinematics;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.minecraft.world.level.ChunkPos;

/** Broadcasts workstation animation cues to players tracking the same chunk. */
@EventBusSubscriber(modid = WorkshopCinematics.MOD_ID)
public final class ServerCinematics {
    private ServerCinematics() {}

    private static boolean supportsBlockKey(String key) {
        String path = key.substring(key.indexOf(':') + 1).toLowerCase(java.util.Locale.ROOT);
        // Keep the server filter independent of client-only classes so dedicated
        // servers never load client rendering code.
        if (containsAny(path, "chest", "barrel", "drawer", "backpack", "shulker",
                "crate", "storage", "sack", "bag", "locker", "safe", "mailbox")) return false;
        return containsAny(path, "mechanical_crafter", "sequenced_assembly",
                "mechanical_press", "pressing", "stamping", "mechanical_mixer",
                "mixer", "mixing", "deployer", "applicator", "assembler", "depot",
                "item_vault_interface", "millstone", "grinder", "saw", "sawmill",
                "cutting", "crushing_wheel", "crusher", "basin", "spout", "casting",
                "foundry", "coke_oven", "distillation_tower", "industrial_crucible",
                "industrial_blasting", "steel_mill", "blast_furnace", "mechanical_drill",
                "drill", "borer", "blaze_burner", "heater", "boiler", "steam_engine",
                "fluid_tank", "tank", "pump", "pipe", "hand_crank", "lever",
                "spell_table", "spellcraft", "spell_binding", "crafting_table",
                "workbench", "smithing_table", "anvil", "grindstone", "tinker",
                "workstation", "cartography_table", "fletching_table", "loom",
                "stonecutter", "enchanting_table", "brewing_stand", "arcane",
                "alchemical", "infusion", "ritual", "inscription_table", "scroll_forge",
                "alchemist_cauldron", "furnace", "smoker", "campfire", "kiln",
                "smelter", "crucible", "cooking_pot", "cooking_station", "skillet",
                "stove", "cutting_board", "knife_block", "food_prep", "food_processor",
                "chef_station", "cannon_builder", "cannon_mount", "boring_machine",
                "cannon_drill", "autocannon", "built_up", "casting_spot", "melting_pot",
                "lathe", "industrial_mixer", "electric_furnace", "industrial_furnace",
                "chemical_reactor", "extractor", "centrifuge", "vat", "refinery",
                "distiller", "pressurizer", "rolling_mill", "sifter", "sieve",
                "thresher", "flour_mill", "grain_mill", "juicer", "squeezer",
                "presser", "fermenter", "composter", "seed_oil", "scribes_table",
                "alchemy_table", "alchemist_table", "imbuement", "arcane_workbench",
                "rune_altar", "ritual_altar", "tinkering_table", "crystal_workbench",
                "crystal_altar", "pedestal", "ritual_table", "altar");
    }

    private static boolean containsAny(String value, String... terms) {
        for (String term : terms) if (value.contains(term)) return true;
        return false;
    }


    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(event.getLevel() instanceof ServerLevel level) || event.getEntity().isSpectator()) return;
        String blockKey = BuiltInRegistries.BLOCK.getKey(level.getBlockState(event.getPos()).getBlock()).toString();
        // Only broadcast cues for blocks the client animation system recognizes.
        if (!supportsBlockKey(blockKey)) return;
        PacketDistributor.sendToPlayersTrackingChunk(level, new ChunkPos(event.getPos()),
                new WorkstationAnimationPayload(event.getEntity().getId(), event.getPos().immutable()));
    }
}
