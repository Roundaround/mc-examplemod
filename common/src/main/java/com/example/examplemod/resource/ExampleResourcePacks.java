package com.example.examplemod.resource;

import com.example.examplemod.content.ExampleModIds;
import me.roundaround.trove.resource.BuiltinResourcePack;
import me.roundaround.trove.resource.PackActivation;
import net.minecraft.network.chat.Component;

// Demo for Trove's BuiltinResourcePack helper. The bundled pack at
// common/src/main/resources/resourcepacks/diamond_blocks/ ships:
//
//   - pack.mcmeta with pack_format=46 (the MC 1.21.4 format) so that on
//     MC 26.1+ the vanilla compatibility check would flag the pack as TOO_OLD
//     and refuse to enable it from the selection screen. forceVersionCompat=true
//     below tells Trove's ResourcePackProfileMixin to widen this pack's
//     supported_formats range to include the current MC pack version (84 for
//     26.1) — the user can then enable it without nag dialogs. Stripping the
//     forceVersionCompat=true flag here is how you verify the mixin is
//     actually doing the widening: without it the same pack greys out in the
//     selection screen.
//
//   - assets/examplemod/models/block/example_block.json overriding the
//     default model so the in-world example_block uses minecraft:block/diamond_block
//     when the pack is active.
//
// Called once at mod-init from each loader's main class — Fabric ModMain,
// NeoForge NeoForgeMod, Forge ForgeMod. Trove's per-loader bridges
// (FabricBuiltinResourcePackBridge / NeoForge / Forge) forward the
// registration to the active loader's pack-discovery hook.
public final class ExampleResourcePacks {

    public static final String DIAMOND_BLOCKS_PACK_ID = "diamond_blocks";

    private ExampleResourcePacks() {
    }

    public static void register() {
        BuiltinResourcePack.register(
                ExampleModIds.NAMESPACE,
                DIAMOND_BLOCKS_PACK_ID,
                Component.translatable("resourcePack.examplemod.diamond_blocks.name"),
                PackActivation.NORMAL,
                true);
    }
}
