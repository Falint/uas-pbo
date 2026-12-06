// Package mengelompokkan class; nama ini mengikuti susunan folder di dalam src/main/java.
package id.ac.laundry.penyimpanan;

import java.io.IOException;

// Interface berisi kontrak. Pengelola memakai kontrak ini, bukan detail implementasi file.
public interface PenyimpananLaundry extends AutoCloseable {
    // throws IOException memberi tahu pemanggil bahwa pembacaan file dapat gagal.
    DataLaundry muat() throws IOException;
    // Implementasi wajib menyimpan seluruh data atau melaporkan kegagalan.
    void simpan(DataLaundry data) throws IOException;
    // Anotasi ini memastikan method berikut mengganti method dari class induk atau interface.
    @Override
    // AutoCloseable memungkinkan penyimpanan ditutup otomatis lewat try-with-resources.
    void close() throws IOException;
}
