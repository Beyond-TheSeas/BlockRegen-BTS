package nl.aurorion.blockregen.compatibility.material;

import com.cryptomorin.xseries.XMaterial;
import dev.lone.itemsadder.api.CustomBlock;
import lombok.extern.java.Log;
import nl.aurorion.blockregen.material.BlockRegenMaterial;
import org.bukkit.Material;
import org.bukkit.block.Block;

@Log
public class ItemsAdderMaterial implements BlockRegenMaterial {

    private final String id;

    public ItemsAdderMaterial(String id) {
        this.id = id;
    }

    @Override
    public boolean check(Block block) {
        CustomBlock customBlock = CustomBlock.byAlreadyPlaced(block);

        if (customBlock == null) {
            return false;
        }

        String placedId = customBlock.getNamespacedID();
        return id.equals(placedId);
    }

    @Override
    public void setType(Block block) {
        CustomBlock customBlock = CustomBlock.getInstance(this.id);
        customBlock.place(block.getLocation());
    }

    @Override
    public XMaterial getType() {
        try {
            Object blockData = CustomBlock.class.getMethod("getBaseBlockData", String.class).invoke(null, this.id);
            Material material = (Material) blockData.getClass().getMethod("getMaterial").invoke(blockData);
            return XMaterial.matchXMaterial(material);
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException(String.format("Invalid ItemsAdder material: %s", this.id), e);
        }
    }

    @Override
    public String getConfigurationString() {
        return id;
    }

    @Override
    public String toString() {
        return "ItemsAdderMaterial{" +
                "id='" + id + '\'' +
                '}';
    }
}
