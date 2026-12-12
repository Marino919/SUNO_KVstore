package suno_kvstore;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BridgingKitTest {

    @Test
    void sanity() {
        assertTrue(true);
    }

    @Test
    void modifyString() {
        String result = BridgingKit.modifyString("OPEN marino");
        assertEquals("OPEN User_files/marino", result);
        result = BridgingKit.modifyString("OPEN ante");
        assertEquals("OPEN User_files/ante", result);
        result =  BridgingKit.modifyString("OPEN ");
        assertEquals("OPEN ", result);
        result = BridgingKit.modifyString("OPEN");
        assertEquals("OPEN", result);
        result =  BridgingKit.modifyString("PUT a b");
        assertEquals("PUT a b", result);
        result = BridgingKit.modifyString("DELETE a");
        assertEquals("DELETE a", result);
        result = BridgingKit.modifyString("OPEN blablaserver_files/usr_pswrd");
        assertEquals("OPEN ", result);
        result = BridgingKit.modifyString("OPEN server_files/usr_pswrd/marino");
        assertEquals("OPEN ", result);
        result = BridgingKit.modifyString("OPEN ABCDserver_files/usr_current_loginabcdEFGH");
        assertEquals("OPEN ", result);
    }
}