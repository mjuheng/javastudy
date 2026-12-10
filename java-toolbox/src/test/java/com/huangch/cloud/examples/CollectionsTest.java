package com.huangch.cloud.examples;

import com.google.common.collect.Sets;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @author huangch
 * @date 2023-10-07
 */
public class CollectionsTest {

    @Test
    public void setsWithDifferentInsertionOrderAreEqual() {
        HashSet<?> objects = Sets.newHashSet("1", "2");
        HashSet<?> objectsa = Sets.newHashSet("2", "1");
        assertEquals(objects, objectsa);
    }
}