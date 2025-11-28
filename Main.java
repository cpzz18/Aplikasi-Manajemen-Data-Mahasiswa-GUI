import java.util.LinkedList;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Cursor;
import javax.swing.SwingUtilities;


class Mahasiswa {
    private String nama, nim, prodi, kelas;
    private int angkatan;
    private double ipk;

    public Mahasiswa(String nama, String nim, String prodi, String kelas, int angkatan, double ipk) {
        this.nama = nama; this.nim = nim; this.prodi = prodi; this.kelas = kelas; this.angkatan = angkatan; this.ipk = ipk;
    }

    public String getNim() {return nim;} public void setNim (String nim) {this.nim = nim;}
    public String getNama() {return nama;} public void setNama (String nama) {this.nama = nama;}
    public String getProdi() {return prodi;} public void setProdi (String prodi) {this.prodi = prodi;}
    public String getKelas() {return kelas;} public void setKelas (String kelas) {this.kelas = kelas;}
    public int getAngkatan() {return angkatan;} public void setAngkatan (int angkatan) {this.angkatan = angkatan;}
    public double getIpk() {return ipk;} public void setIpk (double ipk) {this.ipk = ipk;}

    @Override
    public String toString() {
        return nim + " | " + nama + " | " + prodi + " | " + kelas + " | " + angkatan + " | " + ipk;
    }
}

class TabelMhs {
    private LinkedList<Mahasiswa> daftarMahasiswa = new LinkedList<>();

    // kelr
    private DefaultTableModel model = new DefaultTableModel(new String[]{"NIM", "Nama", "Prodi", "Kelas", "Angkatan", "IPK"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JTable table = new JTable(model);
    

    public TabelMhs() {
        JFrame frame = new JFrame("Manajemen Data Mahasiswa");
        frame.setSize(850, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        //tabel
        table.setFont(new Font("Serif", Font.PLAIN, 14));
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        table.setShowGrid(true);
        table.setGridColor(new Color(180, 180, 180));
        table.getTableHeader().setBackground(new Color(70, 130, 180));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 16));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 50)));
        frame.add(scrollPane, BorderLayout.CENTER);

        //menu tombol
        JPanel panel = new JPanel(new GridLayout(2, 4, 15, 15));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setBackground(new Color(245, 245, 220));

        String[] btnName = {"Tambah Awal", "Tambah Akhir", "Hapus Awal", "Hapus Akhir", "Edit", "Cari", "Lihat Pertama", "Lihat Terakhir"};
       
        for (String name : btnName) {
            JButton btn = new JButton(name);
            btn.setFont(new Font("Serif", Font.BOLD, 14));
            btn.setBackground(new Color(70, 130, 180));
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setBackground(new Color(100, 160, 210)); }
                public void mouseExited(java.awt.event.MouseEvent evt) { btn.setBackground(new Color(70, 130, 180)); }
            });

            panel.add(btn);

            switch (name) {
                case "Tambah Awal" -> btn.addActionListener(e -> tambahMhs(true));
                case "Tambah Akhir" -> btn.addActionListener(e -> tambahMhs(false));
                case "Hapus Awal" -> btn.addActionListener(e -> hapusMhs(true));
                case "Hapus Akhir" -> btn.addActionListener(e -> hapusMhs(false));
                case "Edit" -> btn.addActionListener(e -> editMhs());
                case "Cari" -> btn.addActionListener(e -> cariMhs());
                case "Lihat Pertama" -> btn.addActionListener(e -> lihatMhs(true));
                case "Lihat Terakhir" -> btn.addActionListener(e -> lihatMhs(false));
            }
        }

        frame.add(panel, BorderLayout.SOUTH);
        frame.getContentPane().setBackground(new Color(230, 230, 250));
        frame.setVisible(true);
    }

    //tambah mahasiswa
    private void tambahMhs(boolean diAwal) {
        try {
            String nim = inputAngka("Masukkan NIM:");
            String nama = inputHuruf("Masukkan Nama:");
            String prodi = inputHuruf("Masukkan Prodi:");
            String kelas = inputAngka("Masukkan Kelas:");
            int angkatan = inputAngkatan();
            double ipk = inputIpk();

            if (cariMhs(nim) != null) {
                JOptionPane.showMessageDialog(null, "NIM sudah terdaftar!");
                return;
            }

            Mahasiswa mhsBaru = new Mahasiswa(nama, nim, prodi, kelas, angkatan, ipk);

            if (diAwal) daftarMahasiswa.addFirst(mhsBaru); else daftarMahasiswa.addLast(mhsBaru); refreshTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Input dibatalkan atau tidak valid.");
        }
    }

    //validasi input kosong
    private String inputNonEmpty(String msg) {
        String val;
        do {
            val = JOptionPane.showInputDialog(msg);
            if (val == null) throw new RuntimeException("Input dibatalkan");
            if (val.trim().isEmpty()) JOptionPane.showMessageDialog(null, msg + "Input tidak boleh kosong!");
        }while (val.trim().isEmpty());
        return val.trim();
    }

    // validasi input angka
    private String inputAngka(String msg) {
        String val;     //fitur tambah mahasiswa

        do {
            val = inputNonEmpty(msg);
            if (!val.matches("\\d+")) JOptionPane.showMessageDialog(null, msg + "Input harus berupa angka!");
        }while (!val.matches("\\d+"));
        return val;
    }

    // validasi input huruf
    private String inputHuruf(String msg) {
        String val;
        do {
            val = inputNonEmpty(msg);
            if (!val.matches("[a-zA-Z\\s]+")) JOptionPane.showMessageDialog(null, msg + "Input harus berupa huruf!");
        }while (!val.matches("[a-zA-Z\\s]+"));
        return val;
    }

    // validasi input angkatan
    private int inputAngkatan() {
        int ang;
        do {
            String s = inputAngka("Angkatan (4 digit tahun):");
            ang = Integer.parseInt(s);
            if (ang < 1900 || ang > 2100) JOptionPane.showMessageDialog(null, "Angkatan harus antara 1900-2100!");
        }while (ang < 1900 || ang > 2100);
        return ang;
    }

    // validasi input ipk
    private double inputIpk() {
        double ipk;
        do {
            String s = JOptionPane.showInputDialog("Masukkan IPK (0.0 - 4.0):");
            if (s == null) throw new RuntimeException("Input dibatalkan");
            try {ipk = Double.parseDouble(s);} catch (NumberFormatException e) {ipk = -1;}
            if (ipk < 0.0 || ipk > 4.0) JOptionPane.showMessageDialog(null, "IPK harus antara 0.0 - 4.0!");
        }while (ipk < 0.0 || ipk > 4.0);
        return ipk;
    }

    //hapus mahasiswa
    private void hapusMhs(boolean dariAwal){
        if (!daftarMahasiswa.isEmpty()) {
            Mahasiswa mhs = dariAwal ? daftarMahasiswa.removeFirst() : daftarMahasiswa.removeLast();
            JOptionPane.showMessageDialog(null, "Mahasiswa dengan NIM " + mhs.getNim() + " telah dihapus.");
            refreshTable();
        }else {
            JOptionPane.showMessageDialog(null, "Daftar mahasiswa kosong!");
        }
    }

    //edit mahasiswa
    private void editMhs() {
        String nim = JOptionPane.showInputDialog("Masukkan NIM mahasiswa yang akan diedit:");
        Mahasiswa mhs = cariMhs(nim);
        if (mhs != null) {
            mhs.setNama(inputHuruf("Masukkan Nama baru:"));
            mhs.setProdi(inputHuruf("Masukkan Prodi baru:"));
            mhs.setKelas(inputHuruf("Masukkan Kelas baru:"));
            mhs.setAngkatan(inputAngkatan());
            mhs.setIpk(inputIpk());
            refreshTable();
        }else {
            JOptionPane.showMessageDialog(null, "Mahasiswa dengan NIM " + nim + " tidak ditemukan.");
        }
    }

    //cari mahasiswa
    private void cariMhs() {
        String nim = JOptionPane.showInputDialog("Masukkan NIM mahasiswa yang dicari:");
        Mahasiswa mhs = cariMhs(nim);
        if (mhs != null) JOptionPane.showMessageDialog(null, "Ditemukan: " + mhs);
        else JOptionPane.showMessageDialog(null, "Mahasiswa dengan NIM " + nim + " tidak ditemukan.");
    }

    //lihat mahasiswa pertama/terakhir
    private void lihatMhs(boolean pertama) {
        if (!daftarMahasiswa.isEmpty()) {
            Mahasiswa mhs = pertama ? daftarMahasiswa.getFirst() : daftarMahasiswa.getLast();
            JOptionPane.showMessageDialog(null, (pertama ? "Mahasiswa Pertama: " : "Mahasiswa Terakhir: ") + mhs);
        }else {JOptionPane.showMessageDialog(null, "Daftar mahasiswa kosong!");}
    }

    private Mahasiswa cariMhs(String nim){
        for (Mahasiswa mhs : daftarMahasiswa) if (mhs.getNim().equals(nim)) return mhs;
        return null;
    }

    //refresh tabel
    private void refreshTable(){
        model.setRowCount(0);
        for (Mahasiswa mhs : daftarMahasiswa) {
            model.addRow(new Object[]{mhs.getNim(), mhs.getNama(), mhs.getProdi(), mhs.getKelas(), mhs.getAngkatan(), mhs.getIpk()});
        }
    }
}

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TabelMhs());
    }
}

