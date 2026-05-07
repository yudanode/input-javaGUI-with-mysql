package koneksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import Koneksi.koneksiDB;

/**
 * Form Input Data Karyawan
 *
 * @author FLEX-5
 */
public class formKry extends javax.swing.JFrame {

    private DefaultTableModel tableModel;
    private Connection koneksi = null;
    private koneksiDB db = new koneksiDB();
    private boolean status = false;
    private int baris;

    private String[][] TbData;
    private String[] TbHeader = {"NIP", "Nama", "Jenis Kelamin", "Jabatan"};

    private static final java.util.logging.Logger logger
            = java.util.logging.Logger.getLogger(formKry.class.getName());

    public formKry() {
        initComponents();
        db.koneksiDatabase();
        tampilKry();
        aturText(true, true, true, true);
    }

    public void hapusKry() {
        String nip = txtNip.getText();
        if (JOptionPane.showConfirmDialog(null,
                "Apakah Yakin Data Dihapus '" + nip + "'", "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE)
                == JOptionPane.YES_OPTION) {
            try {
                String sql = "DELETE FROM tblkry WHERE nip='" + nip + "'";
                PreparedStatement stat = db.getKoneksi().prepareStatement(sql);
                try {
                    stat.executeUpdate(sql);
                    baru();
                } catch (SQLException se) {
                    JOptionPane.showMessageDialog(null,
                            "Proses Hapus Gagal :" + se.getMessage(),
                            "Informasi", JOptionPane.ERROR_MESSAGE);
                }
                txtNip.requestFocus();
                stat.close();
            } catch (Exception e) {
            }
            hapusTblkry();
            tampilKry();
        }
    }

    public void hapusTblkry() {
        int row = tableModel.getRowCount();
        for (int i = 0; i < row; i++) {
            tableModel.removeRow(0);
        }
    }

    private void aturText(boolean nip, boolean nama, boolean jk, boolean jabatan) {
        txtNip.setEnabled(nip);
        txtNama.setEnabled(nama);
        rdLaki.setEnabled(jk);
        rdPerempuan.setEnabled(jk);
        cbJabatan.setEnabled(jabatan);
    }

    public void baru() {
        txtNip.requestFocus();
        txtNip.setText("");
        txtNama.setText("");
        rdLaki.setSelected(false);
        rdPerempuan.setSelected(false);
        cbJabatan.setSelectedIndex(0);
        status = false;
        aturText(true, true, true, true);
    }

    public void simpanKry() {
        if (cbJabatan.getSelectedIndex() != 0) {
            try {
                String jk = (rdLaki.isSelected() ? "Laki-Laki" : "Perempuan");
                String query = "INSERT INTO tblkry VALUES('"
                        + txtNip.getText() + "','"
                        + txtNama.getText() + "','" + jk + "','"
                        + cbJabatan.getSelectedItem() + "')";
                Statement st = db.getKoneksi().createStatement();
                st.executeUpdate(query);
                st.close();
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }
            tampilKry();
            baru();
        } else {
            JOptionPane.showMessageDialog(this, "Field jabatan belum dipilih !");
            cbJabatan.grabFocus();
        }
    }

    private void tampilKry() {
        String sql = "SELECT * FROM tblkry";
        db.koneksiDatabase();
        try {
            TbData = tampilDataKry(sql);
            tableModel = new DefaultTableModel(TbData, TbHeader);
            tblData.setModel(tableModel);

            int brs = tableModel.getRowCount();
            if (brs > 0) {
                tblData.setRowSelectionInterval(0, 0);
            }
        } catch (Exception ex) {
            System.out.println("Statement Gagal Dibuat");
            System.out.println(ex.toString());
        }
        tampilText();
    }

    private void tampilText() {
        baris = tblData.getSelectedRow();
        if (baris >= 0) {
            txtNip.setText(tableModel.getValueAt(baris, 0).toString());
            txtNama.setText(tableModel.getValueAt(baris, 1).toString());
            if ("Laki-Laki".equals(tableModel.getValueAt(baris, 2).toString())) {
                rdLaki.setSelected(true);
                rdPerempuan.setSelected(false);
            } else {
                rdLaki.setSelected(false);
                rdPerempuan.setSelected(true);
            }
            if ("Direktur".equals(tableModel.getValueAt(baris, 3).toString())) {
                cbJabatan.setSelectedIndex(1);
            } else if ("Supervisor".equals(tableModel.getValueAt(baris, 3).toString())) {
                cbJabatan.setSelectedIndex(2);
            } else if ("Manajer".equals(tableModel.getValueAt(baris, 3).toString())) {
                cbJabatan.setSelectedIndex(3);
            }
        }
    }

    public void ubahKry() {
        String nip = txtNip.getText();
        String nama = txtNama.getText();
        String jk = (rdLaki.isSelected() ? "Laki-Laki" : "Perempuan");
        String jabatan = (String) cbJabatan.getSelectedItem();
        try {
            String sql = "UPDATE tblkry SET nama='" + nama
                    + "',jk='" + jk
                    + "',jabatan='" + jabatan
                    + "' WHERE nip='" + nip + "'";
            PreparedStatement stat = db.getKoneksi().prepareStatement(sql);
            try {
                stat.executeUpdate(sql);
                baru();
            } catch (SQLException se) {
                JOptionPane.showMessageDialog(null,
                        "Gagal Update Data :" + se.getMessage(), "Informasi",
                        JOptionPane.ERROR_MESSAGE);
            }
            stat.close();
        } catch (Exception e) {
        }
        hapusTblkry();
        tampilKry();
        baru();
    }

    public String[][] tampilDataKry(String query) {
        int i, jmlBaris;
        String[][] temp = null;
        try {
            Statement st = db.getKoneksi().createStatement(
                    ResultSet.TYPE_SCROLL_INSENSITIVE,
                    ResultSet.CONCUR_READ_ONLY
            );
            ResultSet rsKry = st.executeQuery(query);
            rsKry.last();
            jmlBaris = rsKry.getRow();
            rsKry.beforeFirst();
            temp = new String[jmlBaris][4];
            i = 0;
            while (rsKry.next()) {
                temp[i][0] = rsKry.getString("nip");
                temp[i][1] = rsKry.getString("nama");
                temp[i][2] = rsKry.getString("jenis_kelamin");
                temp[i][3] = rsKry.getString("jabatan");
                i++;
            }
            st.close();
        } catch (SQLException se) {
            System.out.println("Gagal Tampil Data " + se.getMessage().toString());
            System.exit(0);
        }
        return temp;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtNip = new javax.swing.JTextField();
        txtNama = new javax.swing.JTextField();
        rdLaki = new javax.swing.JRadioButton();
        rdPerempuan = new javax.swing.JRadioButton();
        cbJabatan = new javax.swing.JComboBox<>();
        tblSimpan = new javax.swing.JButton();  // FIX: nama konsisten btnSimpan → tblSimpan (sesuai deklarasi bawah)
        tblUbah = new javax.swing.JButton();
        tblHapus = new javax.swing.JButton();
        tblTutup = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblData = new javax.swing.JTable();  // FIX: tableModel (JTable) diganti nama tblData agar tidak konflik dengan DefaultTableModel

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Input Data Karyawan");

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 14));
        jLabel1.setText("INPUT DATA KARYAWAN");

        jLabel2.setText("NIP");
        jLabel3.setText("Nama");
        jLabel4.setText("Jenis Kelamin");
        jLabel5.setText("Jabatan");

        txtNama.addActionListener(this::txtNamaActionPerformed);

        rdLaki.setText("Laki-Laki");
        rdLaki.addActionListener(this::rdLakiActionPerformed);

        rdPerempuan.setText("Perempuan");
        rdPerempuan.addActionListener(this::rdPerempuanActionPerformed);

        cbJabatan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {
            "LIST JABATAN", "Direktur", "Supervisor", "Manager"
        }));

        tblSimpan.setText("SIMPAN");
        tblSimpan.addActionListener(this::tblSimpanActionPerformed);

        tblUbah.setText("UBAH");
        tblUbah.addActionListener(this::tblUbahActionPerformed);

        tblHapus.setText("HAPUS");
        tblHapus.addActionListener(this::tblHapusActionPerformed);

        tblTutup.setText("TUTUP");
        tblTutup.addActionListener(this::tblTutupActionPerformed);

        tblData.setModel(new javax.swing.table.DefaultTableModel(
            new Object[][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String[] {"NIP", "Nama", "Jenis Kelamin", "Jabatan"}
        ));
        tblData.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblDataMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblData);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(177, 177, 177)
                        .addComponent(jLabel1))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(46, 46, 46)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5))
                        .addGap(43, 43, 43)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtNip, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(rdLaki)
                            .addComponent(rdPerempuan)
                            .addComponent(cbJabatan, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(73, 73, 73)
                        .addComponent(tblSimpan)
                        .addGap(18, 18, 18)
                        .addComponent(tblUbah)
                        .addGap(18, 18, 18)
                        .addComponent(tblHapus)
                        .addGap(18, 18, 18)
                        .addComponent(tblTutup))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(38, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jLabel1)
                .addGap(37, 37, 37)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtNip, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtNama, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(rdLaki))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(rdPerempuan)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cbJabatan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(31, 31, 31)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(tblSimpan)
                    .addComponent(tblUbah)
                    .addComponent(tblHapus)
                    .addComponent(tblTutup))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtNamaActionPerformed(java.awt.event.ActionEvent evt) {
        // TODO add your handling code here:
    }

    private void tblSimpanActionPerformed(java.awt.event.ActionEvent evt) {
        if (status == false) {
            simpanKry();
        } else {
            ubahKry();
        }
    }

    private void tblUbahActionPerformed(java.awt.event.ActionEvent evt) {
        status = true;
        txtNama.grabFocus();
        aturText(false, true, true, true);
    }

    private void tblHapusActionPerformed(java.awt.event.ActionEvent evt) {
        hapusKry();
        aturText(true, true, true, true);
        baru();
    }

    private void tblTutupActionPerformed(java.awt.event.ActionEvent evt) {
        dispose();
    }

    private void tblDataMouseClicked(java.awt.event.MouseEvent evt) {
        tampilText();
        aturText(false, false, false, false);  // FIX: tambah semicolon
    }

    private void rdLakiActionPerformed(java.awt.event.ActionEvent evt) {
        rdPerempuan.setSelected(false);
    }

    private void rdPerempuanActionPerformed(java.awt.event.ActionEvent evt) {
        rdLaki.setSelected(false);
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(formKry.class.getName()).log(
                    java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> {
            new formKry().setVisible(true);
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JComboBox<String> cbJabatan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JRadioButton rdLaki;
    private javax.swing.JRadioButton rdPerempuan;
    private javax.swing.JTable tblData;       // FIX: nama JTable diganti tblData (bukan tableModel)
    private javax.swing.JButton tblHapus;
    private javax.swing.JButton tblSimpan;
    private javax.swing.JButton tblTutup;
    private javax.swing.JButton tblUbah;
    private javax.swing.JTextField txtNama;
    private javax.swing.JTextField txtNip;
    // End of variables declaration//GEN-END:variables
}
