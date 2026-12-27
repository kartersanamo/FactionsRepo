package com.kartersanamo.database;

@FunctionalInterface
public interface DatabaseTransaction {

    void run(DatabaseSession session) throws Exception;
}
