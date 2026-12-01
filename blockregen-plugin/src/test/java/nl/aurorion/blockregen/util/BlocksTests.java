package nl.aurorion.blockregen.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class BlocksTests {

    @Test
    public void treatsUnknownMaterialAsNonMultiblockCrop() {
        assertFalse(Blocks.isMultiblockCrop(null));
    }
}
