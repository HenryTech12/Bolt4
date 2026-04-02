import com.bolt4.core.DBPageService;
import com.bolt4.storage.DbStorage;

public class Main {

    public static void main(String[] args) {
        String filePath = "C:\\Users\\DELL\\FAANG\\bolt4db";
        DBPageService dbPageService = new DBPageService(filePath);
        dbPageService.createInitPageMetadata("BoltDB", 1, 4096);

        DbStorage dbStorage = new DbStorage(filePath);
        dbStorage.validateDatabase();

        dbStorage.getData(1,0,1,8);
    }
}
