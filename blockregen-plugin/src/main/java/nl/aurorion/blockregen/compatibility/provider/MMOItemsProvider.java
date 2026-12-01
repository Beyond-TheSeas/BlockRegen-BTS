package nl.aurorion.blockregen.compatibility.provider;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.Type;
import net.Indyuce.mmoitems.version.nms.NMSHandler;
import nl.aurorion.blockregen.BlockRegenPlugin;
import nl.aurorion.blockregen.Context;
import nl.aurorion.blockregen.ParseException;
import nl.aurorion.blockregen.compatibility.CompatibilityProvider;
import nl.aurorion.blockregen.compatibility.material.MMOItemsMaterial;
import nl.aurorion.blockregen.conditional.Condition;
import nl.aurorion.blockregen.drop.ItemProvider;
import nl.aurorion.blockregen.material.BlockRegenMaterial;
import nl.aurorion.blockregen.material.MaterialProvider;
import nl.aurorion.blockregen.util.Text;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class MMOItemsProvider extends CompatibilityProvider implements ItemProvider, MaterialProvider {

    private static final Pattern ITEM_PATTERN = Pattern.compile("(\\S+):(\\S+)");

    public MMOItemsProvider(BlockRegenPlugin plugin) {
        super(plugin, "mmoitems");
        setFeatures("materials", "conditions", "drops");
    }

    @Override
    public void onLoad() {
        for (String prefix : getPrefixes()) {
            plugin.getPresetManager().getConditions().addProvider(prefix + "/tool", ((key, node) -> {
                String input = (String) node;
                Matcher matcher = ITEM_PATTERN.matcher(input);
                if (!matcher.matches()) {
                    throw new ParseException("Invalid MMOItem format '" + input + "'. Use 'TYPE:ID'.", true);
                }
                String requiredType = matcher.group(1).toUpperCase();
                String requiredId = matcher.group(2).toUpperCase();

                return Condition.of((ctx) -> {
                    ItemStack tool = (ItemStack) ctx.mustVar("tool");
                    NMSHandler nms = MMOItems.plugin.getNMS();

                    if (tool == null || nms == null) {
                        return false;
                    }

                    if (!nms.hasTag(tool, "MMOITEMS_ITEM_TYPE") || !nms.hasTag(tool, "MMOITEMS_ITEM_ID")) {
                        return false;
                    }

                    String toolType = nms.getStringTag(tool, "MMOITEMS_ITEM_TYPE");
                    if (toolType == null || !toolType.equalsIgnoreCase(requiredType)) {
                        return false;
                    }

                    String toolId = nms.getStringTag(tool, "MMOITEMS_ITEM_ID");
                    if (toolId == null || !toolId.equalsIgnoreCase(requiredId)) {
                        return false;
                    }

                    return true;
                });
            }));
        }
    }

    @Override
    public @NotNull BlockRegenMaterial parseMaterial(@NotNull String input) {
        throw new ParseException("MMOItems custom blocks are not supported on Minecraft 1.12.2.", true);
    }

    @Override
    public @Nullable BlockRegenMaterial load(@NotNull Block block) {
        return null;
    }

    @Override
    public @NotNull Class<?> getClazz() {
        return MMOItemsMaterial.class;
    }

    @Override
    public BlockRegenMaterial createInstance(java.lang.reflect.Type type) {
        return new MMOItemsMaterial(-1);
    }

    @Override
    public @Nullable ItemStack createItem(@NonNull String id, int amount, @NonNull Context context) {
        final Player player = context.get("player", Player.class);
        final Block block = context.get("block", Block.class);

        Matcher matcher = ITEM_PATTERN.matcher(id);

        if (!matcher.matches()) {
            throw new ParseException("Invalid input for MMOItem. Has to have the format of '<type>:<id>'.");
        }

        String typeName = matcher.group(1).toUpperCase();
        Type type = MMOItems.plugin.getTypes().get(typeName);

        if (type == null) {
            throw new ParseException("Invalid MMOItems item type '" + typeName + "'.");
        }

        String itemId = matcher.group(2).toUpperCase();

        ItemStack itemStack = MMOItems.getItem(type, itemId);

        if (itemStack == null) {
            return null;
        }

        itemStack = itemStack.clone();
        itemStack.setAmount(amount);

        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            if (meta.hasDisplayName()) {
                meta.setDisplayName(Text.parse(meta.getDisplayName(), player, block));
            }
            if (meta.hasLore()) {
                meta.setLore(meta.getLore().stream()
                        .map(s -> Text.parse(s, player, block))
                        .collect(Collectors.toList()));
            }
            itemStack.setItemMeta(meta);
        }

        return itemStack;
    }

    @Override
    public @Nullable ItemStack createItem(@NonNull String id, @NonNull Function<String, String> parser, int amount) {
        return null;
    }

    @Override
    public boolean exists(@NotNull String id) {
        Matcher matcher = ITEM_PATTERN.matcher(id);
        if (!matcher.matches()) {
            return false;
        }
        String typeName = matcher.group(1).toUpperCase();
        Type type = MMOItems.plugin.getTypes().get(typeName);
        if (type == null) {
            return false;
        }
        String itemId = matcher.group(2).toUpperCase();
        return MMOItems.getItem(type, itemId) != null;
    }

    public int getFortuneLevel(@Nullable ItemStack item) {
        NMSHandler nms = MMOItems.plugin.getNMS();
        if (item == null || nms == null || !nms.hasTag(item, "MMOITEMS_ITEM_TYPE")) {
            return 0;
        }

        double level = nms.getDoubleTag(item, "MMOITEMS_FORTUNE");
        if (Double.isNaN(level) || level <= 0) {
            return 0;
        }

        return (int) Math.floor(level);
    }
}
