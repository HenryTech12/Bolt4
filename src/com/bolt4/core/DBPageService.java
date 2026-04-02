package com.bolt4.core;

import java.nio.MappedByteBuffer;

public class DBPageService {

    private DatabaseService databaseService;
    private MappedByteBuffer page0;

    public DBPageService(String filePath) {
        this.databaseService = new DatabaseService(filePath);
    }
    public void createInitPageMetadata(String headerName, int version, int PAGE_SIZE) {
            page0 = databaseService.getMappedByteBuffer(0);
            page0.position(0);
            page0.put(headerName.getBytes());

            int newPosition = headerName.getBytes().length;
            page0.putInt(newPosition, version);

            page0.putInt(newPosition + 4, PAGE_SIZE);
        System.out.println("Bolt header initialized with name: " + headerName + ", version: " + version + ", page size: " + PAGE_SIZE);
    }
}
