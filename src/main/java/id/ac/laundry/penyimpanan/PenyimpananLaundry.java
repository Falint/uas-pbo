package id.ac.laundry.penyimpanan;

import java.io.IOException;

/**
 * Kontrak penyimpanan data laundry agar logika bisnis tidak terikat pada detail media penyimpanan.
 */
public interface PenyimpananLaundry extends AutoCloseable {

  DataLaundry muat() throws IOException;

  void simpan(DataLaundry data) throws IOException;

  @Override
  void close() throws IOException;
}
