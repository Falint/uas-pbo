package id.ac.laundry.model;

public class Pelanggan {
    private String id;
    private String nama;
    private String telepon;

    public Pelanggan(String id, String nama, String telepon) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID pelanggan wajib diisi.");
        }
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pelanggan wajib diisi.");
        }
        if (telepon == null || !telepon.trim().matches("^\\+?\\d{8,15}$")) {
            throw new IllegalArgumentException("Nomor telepon harus 8-15 digit dengan '+' opsional di depan.");
        }

        this.id = id.trim();
        this.nama = nama.trim();
        this.telepon = telepon.trim();
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getTelepon() {
        return telepon;
    }
}
