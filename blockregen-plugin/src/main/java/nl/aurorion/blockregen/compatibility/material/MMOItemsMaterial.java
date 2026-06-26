package nl.aurorion.blockregen.compatibility.material;

import com.cryptomorin.xseries.XMaterial;
import lombok.extern.java.Log;
import nl.aurorion.blockregen.material.BlockRegenMaterial;
import org.bukkit.block.Block;

@Log
public class MMOItemsMaterial implements BlockRegenMaterial {

    private final int id;

    public MMOItemsMaterial(int id) {
        this.id = id;
    }

    @Override
    public boolean check(Block block) {
        // MMOItems custom blocks are not supported on Minecraft 1.12.2
        return false;
    }

    @Override
    public void setType(Block block) {
        throw new UnsupportedOperationException("MMOItems custom blocks are not supported on Minecraft 1.12.2.");
    }

    @Override
    public XMaterial getType() {
        return XMaterial.STONE;
    }

    @Override
    public String getConfigurationString() {
        return String.valueOf(this.id);
    }

    @Override
    public String toString() {
        return "MMOItemsMaterial{" +
                "id=" + id +
                '}';
    }
}
