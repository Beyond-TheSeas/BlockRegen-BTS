package nl.aurorion.blockregen.compatibility.material;

import com.cryptomorin.xseries.XMaterial;
import com.nexomc.nexo.api.NexoBlocks;
import com.nexomc.nexo.mechanics.Mechanic;
import lombok.Getter;
import nl.aurorion.blockregen.material.BlockRegenMaterial;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class NexoMaterial implements BlockRegenMaterial {

    @Getter
    private final String itemId;

    public NexoMaterial(String itemId) {
        this.itemId = itemId;
    }

    // Get the mechanic no matter which one the block uses.
    @Nullable
    public static Mechanic getNexoBlock(@NotNull Block block) {
        Mechanic mechanic;
        if (!isCustomBlock(block)) {
            mechanic = null;
        } else {
            switch (block.getType()) {
                case NOTE_BLOCK:
                    mechanic = getBlockMechanic("noteBlockMechanic", block);
                    break;
                case TRIPWIRE:
                    mechanic = getBlockMechanic("stringMechanic", block);
                    break;
                default:
                    mechanic = getCustomBlockMechanic(block);
                    break;
            }
        }
        return mechanic;
    }

    @Override
    public boolean check(Block block) {
        Mechanic mechanic = getNexoBlock(block);
        if (mechanic == null) {
            return false;
        }
        return Objects.equals(mechanic.getItemID(), itemId);
    }

    @Override
    public void setType(Block block) {
        NexoBlocks.place(this.itemId, block.getLocation());
    }

    @Override
    public XMaterial getType() {
        try {
            Object mechanic = NexoBlocks.class.getMethod("customBlockMechanic", String.class).invoke(null, this.itemId);
            if (mechanic == null) {
                throw new IllegalArgumentException(String.format("Invalid Nexo material: %s", this.itemId));
            }
            Object blockData = mechanic.getClass().getMethod("getBlockData").invoke(mechanic);
            Material material = (Material) blockData.getClass().getMethod("getMaterial").invoke(blockData);
            return XMaterial.matchXMaterial(material);
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException(String.format("Invalid Nexo material: %s", this.itemId), e);
        }
    }

    @Nullable
    private static Mechanic getCustomBlockMechanic(@NotNull Block block) {
        try {
            Object blockData = Block.class.getMethod("getBlockData").invoke(block);
            for (java.lang.reflect.Method method : NexoBlocks.class.getMethods()) {
                if (method.getName().equals("customBlockMechanic") && method.getParameterTypes().length == 1
                        && method.getParameterTypes()[0].isInstance(blockData)) {
                    return (Mechanic) method.invoke(null, blockData);
                }
            }
        } catch (ReflectiveOperationException ignored) {
            // BlockData is unavailable before Minecraft 1.13.
        }
        return null;
    }

    private static boolean isCustomBlock(@NotNull Block block) {
        try {
            return (boolean) NexoBlocks.class.getMethod("isCustomBlock", Block.class).invoke(null, block);
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }

    @Nullable
    private static Mechanic getBlockMechanic(@NotNull String methodName, @NotNull Block block) {
        try {
            return (Mechanic) NexoBlocks.class.getMethod(methodName, Block.class).invoke(null, block);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    @Override
    public String getConfigurationString() {
        return this.itemId;
    }

    @Override
    public String toString() {
        return "NexoMaterial{" +
                "itemId='" + itemId + '\'' +
                '}';
    }
}
