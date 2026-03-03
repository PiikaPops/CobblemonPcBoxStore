package com.pcsorter.mixin;

import com.cobblemon.mod.common.client.storage.ClientBox;
import com.cobblemon.mod.common.pokemon.Pokemon;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(ClientBox.class)
public interface ClientBoxAccessor {
    @Accessor(value = "slots", remap = false)
    List<Pokemon> getSlots();
}
