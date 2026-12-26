package com.kartersanamo.factionsrealm;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

final class RealmMessages {

    static final String CHANNEL = "FactionsRealm";
    static final String QUERY = "QUERY";
    static final String STATUS = "STATUS";

    private RealmMessages() {
    }

    static byte[] status(String game, String theme, String version, long startedAt, long graceEndsAt) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.writeUTF(STATUS);
        out.writeUTF(game);
        out.writeUTF(theme);
        out.writeUTF(version);
        out.writeLong(startedAt);
        out.writeLong(graceEndsAt);
        return bytes.toByteArray();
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
