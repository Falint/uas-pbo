package id.ac.laundry.model;

public enum StatusPesanan {
    DITERIMA("Diterima"), DIPROSES("Diproses"),
    SIAP_DIAMBIL("Siap diambil"), SELESAI("Selesai");

    private final String label;

    StatusPesanan(String label) { this.label = label; }

    @Override
    public String toString() { return label; }
}
