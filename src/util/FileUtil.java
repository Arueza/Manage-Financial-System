package util;

import model.Transaksi;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileUtil {

    private static final String FILE_NAME = "transaksi.dat";

    // SIMPAN DATA
    public static void save(List<Transaksi> data) {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(data);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // LOAD DATA
    @SuppressWarnings("unchecked")
    public static List<Transaksi> load() {
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(FILE_NAME))) {

            return (List<Transaksi>) ois.readObject();

        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
