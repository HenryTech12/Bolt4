package com.bolt4.storage;

import com.bolt4.core.DatabaseService;

import java.nio.MappedByteBuffer;

public class DbStorage {

    private DatabaseService databaseService;
    private String headerName = "BoltDB";
    private int version = 1;
    private int pageSize = 4096;
    private static final int DEFAULT_STRING_BYTE = 60;
    private static final String uniqueIdKey = "uniqueId";

    public DbStorage(String filePath) {
        this.databaseService = new DatabaseService(filePath);
    }

    public void validateDatabase() {
        MappedByteBuffer mappedByteBuffer = databaseService.getMappedByteBuffer(0);
        byte[] sig = headerName.getBytes();
        int version = mappedByteBuffer.getInt(headerName.getBytes().length);
        System.out.println("VERSION: " + version);

        int PAGE_SIZE = mappedByteBuffer.getInt(headerName.getBytes().length + 4);
        System.out.println("PAGE_SIZE: " + PAGE_SIZE);

        if(this.version != version) {
            System.out.println("Version mismatch. Expected: " + this.version + ", but got: " + version);
            throw new RuntimeException("Version mismatch. Expected: " + this.version + ", but got: " + version);
        }

        if(this.pageSize != PAGE_SIZE) {
            System.out.println("Page size mismatch. Expected: " + this.pageSize + ", but got: " + PAGE_SIZE);
            throw new RuntimeException("Page size mismatch. Expected: " + this.pageSize + ", but got: " + PAGE_SIZE);
        }
        if(!new String(sig).equals(headerName)) {
            System.out.println("Not a valid Bolt4 Database file. Expected: " + headerName + ", but got: " + new String(sig));
            return;
        }
        System.out.println("Bolt4: Database is validated and Opened: " + new String(sig));
    }

    public void writeData(int pageNo, int slot, int row, int id,String data) {
        MappedByteBuffer page1 = databaseService.getMappedByteBuffer(pageNo);
        int offset = slot * row;
        page1.position(0);
        int id_index = uniqueIdKey.getBytes().length; // fetches unqueId index based on the length of the uniqueIdKey string
        System.out.println("UNIQUE ID_INDEX: " + id_index);

        //checks if there exists data with uniqueId
        if(page1.getInt(id_index) != 0) {
            System.out.println("Data with uniqueId " + id + " already exists at page " + pageNo + ", slot " + slot + ", row " + row);
            throw new RuntimeException("An error occurred while trying to write the data: uniqueId " + id + " already exists");
        }

        //writes the uniqueId to the page at the specified offset
        page1.putInt(id_index, id);

        byte[] dataBytes = new byte[DEFAULT_STRING_BYTE];
        byte[] actualDataBytes = data.getBytes();
        System.arraycopy(actualDataBytes, 0, dataBytes, 0, Math.min(actualDataBytes.length, DEFAULT_STRING_BYTE));
        page1.put(uniqueIdKey.getBytes().length, dataBytes);

         System.out.println("Bolt4DB: Data written to page " + pageNo + ", slot " + slot + ", row " + row + ": id=" + id + ", data=" + data);

    }

    public void getData(int pageNo, int slot, int row, int uniqueId) {
        MappedByteBuffer page1 = databaseService.getMappedByteBuffer(pageNo);
        int id = uniqueIdKey.getBytes().length;
        System.out.println("UNIQUE ID_INDEX: " + id);
        System.out.println("ID: "+id);

        if(uniqueId != id) {
            System.out.println("Data with uniqueId " + uniqueId + " not found at page " + pageNo + ", slot " + slot + ", row " + row);
            throw new RuntimeException("An error occurred while trying to read the data: Invalid uniqueId " + uniqueId);
        }


        byte[] dataBytes = new byte[DEFAULT_STRING_BYTE];
        page1.get(dataBytes);
        String data = new String(dataBytes).trim();

        System.out.println("Bolt4DB: Data read from page " + pageNo + ", slot " + slot + ", row " + row + ": id=" + id + ", data=" + data);
    }
}
