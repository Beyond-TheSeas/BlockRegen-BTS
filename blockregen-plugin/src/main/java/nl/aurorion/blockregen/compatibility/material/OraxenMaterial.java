package nl.aurorion.blockregen.compatibility.material;

import com.cryptomorin.xseries.XMaterial;
import io.th0rgal.oraxen.api.OraxenBlocks;
import io.th0rgal.oraxen.api.OraxenItems;
import io.th0rgal.oraxen.items.ItemBuilder;
import io.th0rgal.oraxen.mechanics.Mechanic;
import lombok.Getter;
import nl.aurorion.blockregen.material.BlockRegenMaterial;
import org.bukkit.block.Block;

import java.util.Objects;

// Check using the Oraxen API whether the destroyed block matches.
public class OraxenMaterial implements BlockRegenMaterial {

    @Getter
    private final String oraxenId;

    public OraxenMaterial(String oraxenId) {
        this.oraxenId = oraxenId;
    }

    @Override
    public boolean check(Block block) {
        Mechanic oraxenBlock;
        try {
            oraxenBlock = (Mechanic) OraxenBlocks.class.getMethod("getOraxenBlock", org.bukkit.Location.class)
                    .invoke(null, block.getLocation());
        } catch (ReflectiveOperationException e) {
            return false;
        }
        return oraxenBlock != null && Objects.equals(oraxenBlock.getItemID(), this.oraxenId);
    }

    @Override
    public void setType(Block block) {
        OraxenBlocks.place(this.oraxenId, block.getLocation());
    }

    @Override
    public XMaterial getType() {
        ItemBuilder item = OraxenItems.getItemById(this.oraxenId);
        if (item == null) {
            throw new IllegalArgumentException(String.format("Invalid oraxen material: %s", this.oraxenId));
        }
        return XMaterial.matchXMaterial(item.build().getType());
    }

    @Override
    public String getConfigurationString() {
        return this.oraxenId;
    }

    @Override
    public String toString() {
        return "OraxenMaterial{" +
                "oraxenId='" + oraxenId + '\'' +
                '}';
    }
}
