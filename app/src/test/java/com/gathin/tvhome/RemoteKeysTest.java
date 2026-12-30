package com.gathin.tvhome;

import org.junit.Test;
import static org.junit.Assert.*;

public class RemoteKeysTest {
    @Test public void holdTimePicksTheHoldApp() {
        assertEquals("hold.app", RemoteKeys.target("app", "hold.app", RemoteKeys.HOLD_MS));
        assertEquals("hold.app", RemoteKeys.target("app", "hold.app", 5000));
        assertEquals("app", RemoteKeys.target("app", "hold.app", RemoteKeys.HOLD_MS - 1));
        assertEquals("app", RemoteKeys.target("app", null, 5000));
        assertNull(RemoteKeys.target(null, "hold.app", 0));
    }
}
