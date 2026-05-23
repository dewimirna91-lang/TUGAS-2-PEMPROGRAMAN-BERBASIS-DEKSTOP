import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    private static final ArrayList<Menu> daftarMenu = new ArrayList<>();
    private static final Scanner scanner = new Scanner(StringConvert());

    //untuk menangani masalah input scanner di beberapa lingkungan kerja Java
    private static java.io.InputStream StringConvert() {
        return System.in;
    }

    @SuppressWarnings("ConvertToStringSwitch")
    public static void main(String[] args) {
        initMenu();
        while (true) {
            System.out.println("\n=== APLIKASI RESTORAN ===");
            System.out.println("1. Menu Pelanggan (Pemesanan)");
            System.out.println("2. Manajemen Menu (Pemilik)");
            System.out.println("3. Keluar Aplikasi");
            System.out.print("Pilih menu utama: ");
            
            String pilihan = scanner.nextLine();
            if (pilihan.equals("1")) {
                menuPelanggan();
            } else if (pilihan.equals("2")) {
                manajemenMenu();
            } else if (pilihan.equals("3")) {
                System.out.println("Terima kasih telah menggunakan aplikasi ini!");
                break;
            } else {
                System.out.println("Pilihan tidak valid! Silakan coba lagi.");
            }
        }
    }

    //minimal 4 makanan dan 4 minuman
    private static void initMenu() {
        daftarMenu.add(new Menu("Nasi Goreng Spesial", 25000, "Makanan"));
        daftarMenu.add(new Menu("Mie Ayam Jamur", 20000, "Makanan"));
        daftarMenu.add(new Menu("Ayam Bakar Taliwang", 35000, "Makanan"));
        daftarMenu.add(new Menu("Sate Ayam (10 Tusuk)", 28000, "Makanan"));
        
        daftarMenu.add(new Menu("Es Teh Manis", 5000, "Minuman"));
        daftarMenu.add(new Menu("Jus Alpukat", 15000, "Minuman"));
        daftarMenu.add(new Menu("Kopi Susu Gula Aren", 18000, "Minuman"));
        daftarMenu.add(new Menu("Es Jeruk Peras", 8000, "Minuman"));
    }

    // Menampilkan daftar menu yang tersedia
    private static void tampilkanDaftarMenu() {
        System.out.println("\n================ DAFTAR MENU ================");
        System.out.println("--- KATEGORI MAKANAN ---");
        @SuppressWarnings("unused")
        int nomor = 1;
        for (int i = 0; i < daftarMenu.size(); i++) {
            if (daftarMenu.get(i).getKategori().equalsIgnoreCase("Makanan")) {
                System.out.printf("%d. %-25s : Rp %,.0f\n", (i + 1), daftarMenu.get(i).getNama(), daftarMenu.get(i).getHarga());
            }
        }
        System.out.println("\n--- KATEGORI MINUMAN ---");
        for (int i = 0; i < daftarMenu.size(); i++) {
            if (daftarMenu.get(i).getKategori().equalsIgnoreCase("Minuman")) {
                System.out.printf("%d. %-25s : Rp %,.0f\n", (i + 1), daftarMenu.get(i).getNama(), daftarMenu.get(i).getHarga());
            }
        }
        System.out.println("=============================================");
    }

    // Fitur Pemesanan Pelanggan
    private static void menuPelanggan() {
        ArrayList<Menu> pesananMenu = new ArrayList<>();
        ArrayList<Integer> pesananJumlah = new ArrayList<>();

        while (true) {
            tampilkanDaftarMenu();
            System.out.println("Ketik 'selesai' jika sudah selesai memesan.");
            System.out.print("Masukkan NOMOR menu yang ingin dipesan: ");
            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("selesai")) {
                if (pesananMenu.isEmpty()) {
                    System.out.println("Anda belum memesan apapun. Kembali ke menu utama.");
                    return;
                }
                break;
            }

            try {
                int indeksMenu = Integer.parseInt(input) - 1;
                if (indeksMenu >= 0 && indeksMenu < daftarMenu.size()) {
                    Menu menuTerpilih = daftarMenu.get(indeksMenu);
                    System.out.print("Masukkan jumlah untuk " + menuTerpilih.getNama() + ": ");
                    int jumlah = Integer.parseInt(scanner.nextLine());
                    
                    if (jumlah <= 0) {
                        System.out.println("Jumlah harus lebih dari 0!");
                        continue;
                    }

                    // Gabungkan jika menu yang sama dipesan lagi
                    int posisiEksis = pesananMenu.indexOf(menuTerpilih);
                    if (posisiEksis != -1) {
                        pesananJumlah.set(posisiEksis, pesananJumlah.get(posisiEksis) + jumlah);
                    } else {
                        pesananMenu.add(menuTerpilih);
                        pesananJumlah.add(jumlah);
                    }
                    System.out.println("Berhasil menambahkan ke pesanan.");
                } else {
                    System.out.println("Nomor menu tidak ditemukan! Silakan input kembali.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Input tidak valid! Masukkan nomor menu atau ketik 'selesai'.");
            }
        }

        hitungDanCetakStruk(pesananMenu, pesananJumlah);
    }

    // Menghitung Biaya dan Mencetak Struk
    private static void hitungDanCetakStruk(ArrayList<Menu> pesananMenu, ArrayList<Integer> pesananJumlah) {
        double totalAwal = 0;
        int totalQtyMinuman = 0;
        double hargaMinumanTermurah = Double.MAX_VALUE;
        boolean adaMinuman = false;

        // Hitung total dasar belanjaan
        for (int i = 0; i < pesananMenu.size(); i++) {
            Menu m = pesananMenu.get(i);
            int qty = pesananJumlah.get(i);
            totalAwal += m.getHarga() * qty;

            if (m.getKategori().equalsIgnoreCase("Minuman")) {
                adaMinuman = true;
                totalQtyMinuman += qty;
                if (m.getHarga() < hargaMinumanTermurah) {
                    hargaMinumanTermurah = m.getHarga();
                }
            }
        }

        // Logika Promo
        double diskon = 0;
        if (totalAwal > 100000) {
            diskon = totalAwal * 0.10;
        }

        double potonganBeli1Gratis1 = 0;
        boolean dapatPromoMinuman = false;
        if (totalAwal > 50000 && adaMinuman && totalQtyMinuman >= 2) {
            dapatPromoMinuman = true;
            potonganBeli1Gratis1 = hargaMinumanTermurah; // Gratis 1 minuman dengan harga termurah dari yang dipesan
        }

        double totalSetelahDiskon = totalAwal - diskon - potonganBeli1Gratis1;
        double pajak = totalSetelahDiskon * 0.10;
        double biayaPelayanan = 20000;
        double totalAkhir = totalSetelahDiskon + pajak + biayaPelayanan;

        // Cetak Layar Struk
        System.out.println("\n=============================================");
        System.out.println("               STRUK PESANAN                 ");
        System.out.println("=============================================");
        for (int i = 0; i < pesananMenu.size(); i++) {
            Menu m = pesananMenu.get(i);
            int qty = pesananJumlah.get(i);
            double subTotal = m.getHarga() * qty;
            System.out.printf("%-22s %2d x Rp %,6.0f = Rp %,7.0f\n", m.getNama(), qty, m.getHarga(), subTotal);
        }
        System.out.println("---------------------------------------------");
        System.out.printf("Total Item Belanja         : Rp %,10.0f\n", totalAwal);
        
        if (diskon > 0) {
            System.out.printf("Diskon 10%% (>100rb)        : -Rp %,9.0f\n", diskon);
        }
        if (dapatPromoMinuman) {
            System.out.printf("Promo Beli 1 Gratis 1      : -Rp %,9.0f\n", potonganBeli1Gratis1);
        }
        
        System.out.printf("Total Setelah Promo        : Rp %,10.0f\n", totalSetelahDiskon);
        System.out.printf("Pajak PB1 (10%%)            : Rp %,10.0f\n", pajak);
        System.out.printf("Biaya Pelayanan            : Rp %,10.0f\n", biayaPelayanan);
        System.out.println("---------------------------------------------");
        System.out.printf("TOTAL KESELURUHAN BIAYA    : Rp %,10.0f\n", totalAkhir);
        System.out.println("=============================================");
        System.out.print("\nTekan Enter untuk kembali ke menu utama...");
        scanner.nextLine();
    }

    // Fitur Manajemen Menu (Pemilik)
    @SuppressWarnings("ConvertToStringSwitch")
    private static void manajemenMenu() {
        while (true) {
            System.out.println("\n=== MANAJEMEN MENU (PEMILIK) ===");
            System.out.println("1. Tambah Menu Baru");
            System.out.println("2. Ubah Harga Menu");
            System.out.println("3. Hapus Menu");
            System.out.println("4. Kembali ke Menu Utama");
            System.out.print("Pilih opsi manajemen: ");
            String pilihan = scanner.nextLine();

            if (pilihan.equals("1")) {
                tambahMenuBaru();
            } else if (pilihan.equals("2")) {
                ubahHargaMenu();
            } else if (pilihan.equals("3")) {
                hapusMenu();
            } else if (pilihan.equals("4")) {
                break;
            } else {
                System.out.println("Pilihan tidak valid! Masukkan angka 1-4.");
            }
        }
    }

    private static void tambahMenuBaru() {
        System.out.println("\n--- TAMBAH MENU BARU ---");
        System.out.print("Masukkan nama menu baru: ");
        String nama = scanner.nextLine();
        
        double harga = 0;
        while (true) {
            try {
                System.out.print("Masukkan harga menu: ");
                harga = Double.parseDouble(scanner.nextLine());
                if (harga >= 0) break;
                System.out.println("Harga tidak boleh negatif!");
            } catch (NumberFormatException e) {
                System.out.println("Input harga harus berupa angka!");
            }
        }

        String kategori = "";
        while (true) {
            System.out.print("Masukkan kategori (Makanan/Minuman): ");
            kategori = scanner.nextLine();
            if (kategori.equalsIgnoreCase("Makanan") || kategori.equalsIgnoreCase("Minuman")) {
                // Formatting teks standard kapitalisasi depan
                kategori = kategori.substring(0, 1).toUpperCase() + kategori.substring(1).toLowerCase();
                break;
            }
            System.out.println("Kategori tidak valid! Harus 'Makanan' atau 'Minuman'.");
        }

        daftarMenu.add(new Menu(nama, harga, kategori));
        System.out.println("Menu '" + nama + "' sukses ditambahkan ke daftar restoran.");
    }

    private static void ubahHargaMenu() {
        while (true) {
            tampilkanDaftarMenu();
            System.out.print("Masukkan NOMOR menu yang ingin diubah harganya: ");
            String input = scanner.nextLine();

            try {
                int indeks = Integer.parseInt(input) - 1;
                if (indeks >= 0 && indeks < daftarMenu.size()) {
                    Menu m = daftarMenu.get(indeks);
                    
                    System.out.print("Masukkan harga BARU untuk " + m.getNama() + ": ");
                    double hargaBaru = Double.parseDouble(scanner.nextLine());

                    System.out.print("Apakah Anda yakin ingin mengubah harga menjadi Rp " + hargaBaru + "? (Ya/Tidak): ");
                    String konfirmasi = scanner.nextLine();

                    if (konfirmasi.equalsIgnoreCase("Ya")) {
                        m.setHarga(hargaBaru);
                        System.out.println("Harga berhasil diperbarui!");
                    } else {
                        System.out.println("Perubahan harga dibatalkan.");
                    }
                    break; // Kembali ke menu pengelolaan
                } else {
                    System.out.println("Nomor menu di luar jangkauan! Silakan input kembali.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Input tidak valid! Pastikan memasukkan nomor daftar menu yang berupa angka.");
            }
        }
    }

    private static void hapusMenu() {
        while (true) {
            tampilkanDaftarMenu();
            System.out.print("Masukkan NOMOR menu yang ingin dihapus: ");
            String input = scanner.nextLine();

            try {
                int indeks = Integer.parseInt(input) - 1;
                if (indeks >= 0 && indeks < daftarMenu.size()) {
                    Menu m = daftarMenu.get(indeks);

                    System.out.print("Apakah Anda yakin ingin MENGHAPUS '" + m.getNama() + "' dari daftar? (Ya/Tidak): ");
                    String konfirmasi = scanner.nextLine();

                    if (konfirmasi.equalsIgnoreCase("Ya")) {
                        daftarMenu.remove(indeks);
                        System.out.println("Menu berhasil dihapus dari sistem!");
                    } else {
                        System.out.println("Penghapusan dibatalkan.");
                    }
                    break; // Kembali ke menu pengelolaan
                } else {
                    System.out.println("Nomor menu tidak valid! Silakan input kembali.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Input tidak valid! Masukkan nomor menu dalam bentuk angka.");
            }
        }
    }
}