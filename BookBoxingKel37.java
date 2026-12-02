// Tugas Modul 8 - GUI Programming
// Sistem Book Boxing Online | Kelompok37 Shift06

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class BookBoxingKel37 {

    static final String WATERMARK = "Kelompok37 Shift06";
    static final String[] HARI = {"Senin", "Selasa", "Rabu", "Kamis",
            "Jumat", "Sabtu", "Minggu"};
    static final String[] JAM = {"08:00 - 10:00", "16:00 - 18:00",
            "19:00 - 21:00"};

    static final Color MERAH = new Color(140, 25, 25);
    static final Color HIJAU = new Color(30, 120, 50);

    // semua slot disimpan dengan kunci "hari|jam"
    private final Map<String, Slot> dataSlot = new HashMap<>();

    private final CardLayout kartu = new CardLayout();
    final JPanel isi = new JPanel(kartu);

    JComboBox<String> cbHari = new JComboBox<>(HARI);
    JRadioButton[] rbJam = new JRadioButton[JAM.length];
    JLabel lblKapasitas = new JLabel();
    DefaultListModel<String> modelNama = new DefaultListModel<>();
    JTextField tfNama = new JTextField(9);
    JButton btnBook = new JButton("Book Sekarang");
    JLabel lblStatus = new JLabel(" ");

    public BookBoxingKel37() {
        // satu objek Slot untuk setiap kombinasi hari dan jam
        for (String h : HARI) {
            for (String j : JAM) {
                dataSlot.put(h + "|" + j, new Slot(h, j));
            }
        }

        isi.add(buatHalamanMenu(), "menu");
        isi.add(buatHalamanBooking(), "booking");
    }

    // ---------- Halaman 1: menu utama ----------
    private JPanel buatHalamanMenu() {
        JPanel halaman = new JPanel(new BorderLayout());

        JPanel tengah = new JPanel();
        tengah.setLayout(new BoxLayout(tengah, BoxLayout.Y_AXIS));
        tengah.setBorder(BorderFactory.createEmptyBorder(70, 0, 0, 0));

        JLabel judul = new JLabel("SISTEM BOOK BOXING ONLINE");
        judul.setFont(new Font("SansSerif", Font.BOLD, 26));
        judul.setForeground(MERAH);
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Pesan jadwal latihan tinju tanpa antre di tempat");
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnBookMenu = new JButton("Book Boxing");
        JButton btnKeluar = new JButton("Keluar");
        for (JButton b : new JButton[]{btnBookMenu, btnKeluar}) {
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setMaximumSize(new Dimension(200, 40));
            b.setPreferredSize(new Dimension(200, 40));
        }

        btnBookMenu.addActionListener(e -> {
            lblStatus.setText(" ");
            tampilkanSlot();
            kartu.show(isi, "booking");
        });
        btnKeluar.addActionListener(e -> {
            int pilih = JOptionPane.showConfirmDialog(isi,
                    "Yakin ingin keluar dari aplikasi?", "Konfirmasi",
                    JOptionPane.YES_NO_OPTION);
            if (pilih == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        tengah.add(judul);
        tengah.add(Box.createVerticalStrut(10));
        tengah.add(sub);
        tengah.add(Box.createVerticalStrut(40));
        tengah.add(btnBookMenu);
        tengah.add(Box.createVerticalStrut(15));
        tengah.add(btnKeluar);

        halaman.add(tengah, BorderLayout.CENTER);
        halaman.add(buatWatermark(), BorderLayout.SOUTH);
        return halaman;
    }

    // ---------- Halaman 2: pilih jadwal dan book ----------
    private JPanel buatHalamanBooking() {
        JPanel halaman = new JPanel(new BorderLayout(10, 10));
        halaman.setBorder(BorderFactory.createEmptyBorder(15, 20, 5, 20));

        JLabel judul = new JLabel("Pilih Jadwal Latihan");
        judul.setFont(new Font("SansSerif", Font.BOLD, 20));
        judul.setForeground(MERAH);
        halaman.add(judul, BorderLayout.NORTH);

        // panel kiri: hari dan jam
        JPanel kiri = new JPanel();
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.add(new JLabel("Hari:"));
        kiri.add(Box.createVerticalStrut(5));
        cbHari.setMaximumSize(new Dimension(180, 28));
        cbHari.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbHari.addActionListener(e -> tampilkanSlot());
        kiri.add(cbHari);
        kiri.add(Box.createVerticalStrut(15));
        kiri.add(new JLabel("Jam latihan:"));

        ButtonGroup grup = new ButtonGroup();
        for (int i = 0; i < JAM.length; i++) {
            rbJam[i] = new JRadioButton(JAM[i]);
            rbJam[i].addActionListener(e -> tampilkanSlot());
            grup.add(rbJam[i]);
            kiri.add(rbJam[i]);
        }
        rbJam[0].setSelected(true);

        // panel kanan: info slot, daftar nama, form book
        JPanel kanan = new JPanel(new BorderLayout(5, 5));
        lblKapasitas.setFont(new Font("SansSerif", Font.BOLD, 14));
        kanan.add(lblKapasitas, BorderLayout.NORTH);

        JList<String> daftar = new JList<>(modelNama);
        JScrollPane gulir = new JScrollPane(daftar);
        gulir.setBorder(BorderFactory.createTitledBorder("Yang sudah book"));
        kanan.add(gulir, BorderLayout.CENTER);

        JPanel bawahKanan = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        bawahKanan.add(new JLabel("Nama:"));
        bawahKanan.add(tfNama);
        bawahKanan.add(btnBook);
        btnBook.addActionListener(e -> prosesBook());
        tfNama.addActionListener(e -> prosesBook());
        kanan.add(bawahKanan, BorderLayout.SOUTH);

        JPanel tengah = new JPanel(new GridLayout(1, 2, 20, 0));
        tengah.add(kiri);
        tengah.add(kanan);
        halaman.add(tengah, BorderLayout.CENTER);

        // panel bawah: status, tombol kembali, watermark
        JPanel bawah = new JPanel(new BorderLayout());
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 13));
        bawah.add(lblStatus, BorderLayout.NORTH);

        JButton btnKembali = new JButton("Kembali");
        btnKembali.addActionListener(e -> kartu.show(isi, "menu"));
        JPanel barisKembali = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barisKembali.add(btnKembali);
        bawah.add(barisKembali, BorderLayout.CENTER);
        bawah.add(buatWatermark(), BorderLayout.SOUTH);
        halaman.add(bawah, BorderLayout.SOUTH);

        return halaman;
    }

    private JLabel buatWatermark() {
        JLabel w = new JLabel(WATERMARK, SwingConstants.CENTER);
        w.setFont(new Font("SansSerif", Font.ITALIC, 12));
        w.setForeground(Color.GRAY);
        w.setBorder(BorderFactory.createEmptyBorder(4, 0, 6, 0));
        return w;
    }

    // ---------- logika ----------
    Slot slotTerpilih() {
        String hari = (String) cbHari.getSelectedItem();
        String jam = JAM[0];
        for (int i = 0; i < rbJam.length; i++) {
            if (rbJam[i].isSelected()) {
                jam = JAM[i];
            }
        }
        return dataSlot.get(hari + "|" + jam);
    }

    // dipanggil setiap hari atau jam diganti
    void tampilkanSlot() {
        Slot s = slotTerpilih();

        modelNama.clear();
        for (String nama : s.daftarNama()) {
            modelNama.addElement(nama);
        }
        lblKapasitas.setText("Terisi " + s.jumlah() + " dari " + Slot.KAPASITAS + " orang");

        if (s.penuh()) {
            tampilStatus("Maaf, kelas ini penuh", MERAH);
        } else {
            tampilStatus("Masih ada " + s.sisa() + " tempat kosong", HIJAU);
        }
    }

    void prosesBook() {
        Slot s = slotTerpilih();
        String nama = tfNama.getText().trim();

        if (s.penuh()) {
            tampilStatus("Maaf, kelas ini penuh", MERAH);
        } else if (nama.isEmpty()) {
            tampilStatus("Nama tidak boleh kosong", MERAH);
        } else if (s.sudahBook(nama)) {
            tampilStatus(nama + " sudah terdaftar di kelas ini", MERAH);
        } else {
            s.tambah(nama);
            tfNama.setText("");
            tampilkanSlot();
            if (s.penuh()) {
                tampilStatus("Booking atas nama " + nama
                        + " berhasil. Kelas ini sekarang penuh", HIJAU);
            } else {
                tampilStatus("Booking atas nama " + nama + " berhasil", HIJAU);
            }
        }
    }

    private void tampilStatus(String pesan, Color warna) {
        lblStatus.setText(pesan);
        lblStatus.setForeground(warna);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame jendela = new JFrame("Sistem Book Boxing Online - " + WATERMARK);
            jendela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            jendela.setContentPane(new BookBoxingKel37().isi);
            jendela.setSize(640, 500);
            jendela.setResizable(false);
            jendela.setLocationRelativeTo(null);
            jendela.setVisible(true);
        });
    }
}

// Satu objek Slot mewakili satu jam latihan pada satu hari.
// Peserta disimpan dalam Queue sehingga urutan book tetap terjaga (FIFO).
class Slot {
    static final int KAPASITAS = 6;

    private final String hari;
    private final String jam;
    private final Queue<String> peserta = new LinkedList<>();

    Slot(String hari, String jam) {
        this.hari = hari;
        this.jam = jam;
    }

    int jumlah() {
        return peserta.size();
    }

    int sisa() {
        return KAPASITAS - peserta.size();
    }

    boolean penuh() {
        return peserta.size() >= KAPASITAS;
    }

    boolean sudahBook(String nama) {
        for (String p : peserta) {
            if (p.equalsIgnoreCase(nama)) {
                return true;
            }
        }
        return false;
    }

    void tambah(String nama) {
        peserta.offer(nama);
    }

    List<String> daftarNama() {
        return new ArrayList<>(peserta);
    }

    String getHari() {
        return hari;
    }

    String getJam() {
        return jam;
    }
}
