package nl.aurorion.blockregen.material.builtin;

import com.cryptomorin.xseries.XMaterial;
import nl.aurorion.blockregen.material.BlockRegenMaterial;
import org.bukkit.Material;
import org.bukkit.block.Block;

/**
 * Material registered by the Bukkit-compatible server but unknown to XMaterial.
 */
public class BukkitMaterial implements BlockRegenMaterial {

    private Material material;

    public BukkitMaterial(Material material) {
        this.material = material;
    }

    @Override
    public boolean check(Block block) {
        return block.getType() == material;
    }

    @Override
    public void setType(Block block) {
        block.setType(material);
    }

    @Override
    public XMaterial getType() {
        // Used only for vanilla crop/ground checks. Modded blocks are ordinary blocks by default.
        return XMaterial.STONE;
    }

    @Override
    public String getConfigurationString() {
        return material.name();
    }

    @Override
    public String toString() {
        return "BukkitMaterial{" +
                "material=" + material +
                '}';
    }
}
