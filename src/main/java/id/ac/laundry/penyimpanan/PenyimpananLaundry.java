package id.ac.laundry.penyimpanan;

import java.io.IOException;

public interface PenyimpananLaundry extends AutoCloseable {
    DataLaundry muat() throws IOException;
    void simpan(DataLaundry data) throws IOException;
    @Override
    void close() throws IOException;
}
