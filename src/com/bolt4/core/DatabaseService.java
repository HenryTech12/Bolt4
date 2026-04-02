package com.bolt4.core;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;

public class DatabaseService {

    /*
    * Use Memory Mapping to create a teleportation work flow
    * for fast access to data. This will allow us to quickly load and unload data as needed, without having to worry about the underlying file system.
    * */

    // Uses RandomAccessFile in order to move around via pointers
    private RandomAccessFile randomAccessFile;
    // Uses File Channel to create a memory mapped highway that moves the data
    private FileChannel fileChannel;
    //Allocates 4096 bytes of memory for each pages
    private static final int pageSize = 4096;

    public DatabaseService(String filePath) {
        try {
            File file = new File(filePath);
            if(file.exists()) {
                System.out.println("File already exists at: " + filePath);
            } else {
                System.out.println("File does not exist. Creating new file at: " + filePath);
                file.createNewFile();
            }
            this.randomAccessFile = new RandomAccessFile(file, "rw");
            this.fileChannel = randomAccessFile.getChannel();
        } catch (RuntimeException | FileNotFoundException e) {
            System.out.println("An error occurred while trying to access the file: " + e.getMessage());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public MappedByteBuffer getMappedByteBuffer(long pageNumber) {
        MappedByteBuffer mappedByte = null;
        try {
            long offset = pageSize * pageNumber;
            mappedByte = fileChannel.map(FileChannel.MapMode.READ_WRITE, offset,
                    pageSize);
        }
        catch (RuntimeException | IOException runtimeException) {
            System.out.println("An error occurred while trying to map the file: " + runtimeException.getMessage());
        }
        return mappedByte;
    }

}
