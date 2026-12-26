package com.kartersanamo.hub.realm;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;

final class RealmMessages {

    static final String CHANNEL = "FactionsRealm";
    static final String QUERY = "QUERY";
    static final String STATUS = "STATUS";

    private RealmMessages() {
    }

    static DataInputStream open(byte[] message) throws IOException {
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(message));
        if (message != null && message.length >= 2) {
            int declared = ((message[0] & 0xFF) << 8) | (message[1] & 0xFF);
            if (declared == message.length - 2) {
                in.readShort();
            }
        }
        return in;
    }
}
