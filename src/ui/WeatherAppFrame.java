/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ui;

/**
 *
 * @author loona
 */
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

public class WeatherAppFrame extends javax.swing.JFrame {

    /**
     * Creates new form WeatherAppFrame
     */
    private final service.WeatherService svc = new service.WeatherService();
    public WeatherAppFrame() {
        initComponents();
        
// ====== POLISH UI RINGAN ======
// Warna & feel ringan (tetap Nimbus)
UIManager.put("control", new Color(0xF3F4F6));
UIManager.put("Table.alternateRowColor", new Color(0xF8FAFC));
SwingUtilities.updateComponentTreeUI(this);

// Ukuran & layout dasar
setMinimumSize(new Dimension(620, 520));
panelNorth.setBorder(new EmptyBorder(10,10,0,10));
panelCenter.setBorder(new EmptyBorder(10,10,10,10));
panelSouth.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 8));

// Judul & ikon lebih “menonjol”
lblDeskripsi.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
lblDeskripsi.setFont(lblDeskripsi.getFont().deriveFont(java.awt.Font.BOLD, 17f));
lblIkonCuaca.setPreferredSize(new Dimension(128, 128));

Color sub = new Color(0x6B7280);
lblTempKelembapan.setForeground(sub);
lblAnginTekanan.setForeground(sub);

// Tabel: zebra, header tebal, tinggi baris
tblRiwayat.setFillsViewportHeight(true);
tblRiwayat.setShowGrid(false);
tblRiwayat.setRowHeight(24);
tblRiwayat.getTableHeader()
          .setFont(tblRiwayat.getTableHeader().getFont().deriveFont(java.awt.Font.BOLD, 12f));

// Tooltip & mnemonic
btnCek.setMnemonic('C');          btnCek.setToolTipText("Ambil data (Enter)");
btnSimpanCSV.setMnemonic('S');    btnSimpanCSV.setToolTipText("Simpan ke CSV (Ctrl+S)");
btnMuatCSV.setMnemonic('M');      btnMuatCSV.setToolTipText("Muat dari CSV (Ctrl+O)");

// Shortcut Ctrl+S dan Ctrl+O
InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
ActionMap am = getRootPane().getActionMap();
im.put(KeyStroke.getKeyStroke("control S"), "saveCsv");
im.put(KeyStroke.getKeyStroke("control O"), "openCsv");
am.put("saveCsv", new AbstractAction(){ public void actionPerformed(java.awt.event.ActionEvent e){ btnSimpanCSV.doClick(); }});
am.put("openCsv", new AbstractAction(){ public void actionPerformed(java.awt.event.ActionEvent e){ btnMuatCSV.doClick(); }});

// Panel info dengan latar lembut
pnlInfo.setOpaque(true);
pnlInfo.setBackground(new Color(0xE5E7EB));
pnlInfo.setBorder(new EmptyBorder(14,14,14,14));

        
    System.out.println("OWM key (masked): " + maskKey(System.getProperty("OWM_API_KEY")));
    System.out.println("OWM key env (masked): " + maskKey(System.getenv("OWM_API_KEY")));
    setTitle("Aplikasi Cek Cuaca");
    setLocationRelativeTo(null);
    getRootPane().setDefaultButton(btnCek);
    btnMuatFavorit.setVisible(false);

    try {
        java.awt.Container p2 = jScrollPane1.getParent();
        if (p2 != null) p2.remove(jScrollPane1);
    } catch (Exception ignore) {}
    panelCenter.add(pnlInfo, java.awt.BorderLayout.CENTER);
    panelCenter.add(jScrollPane1, java.awt.BorderLayout.SOUTH);
    jScrollPane1.setPreferredSize(new java.awt.Dimension(100, 180));

    jScrollPane1.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

    
    // label awal
    lblIkonCuaca.setText("—");
    lblDeskripsi.setText("—");
    lblTempKelembapan.setText("—");
    lblAnginTekanan.setText("—");

    // kosongkan combo default
    cbFavorit.removeAllItems();
    try {
    loadFavoritesToCombo();
} catch (Exception ignore) {}

    
    
// --- tabel riwayat --- 
javax.swing.table.DefaultTableModel model =
    new javax.swing.table.DefaultTableModel(
        new Object[]{"Waktu","Kota","Kondisi","Suhu(°C)","RH(%)","Angin(m/s)","Tekanan(hPa)"}, 0
    ) {
        @Override public boolean isCellEditable(int r,int c){ return false; }
    };

tblRiwayat.setModel(model);
tblRiwayat.setAutoCreateRowSorter(true);

// styling & lebar kolom 
tblRiwayat.setFillsViewportHeight(true);
tblRiwayat.setShowGrid(false);
tblRiwayat.setRowHeight(24);
tblRiwayat.getTableHeader().setFont(
    tblRiwayat.getTableHeader().getFont().deriveFont(java.awt.Font.BOLD, 12f)
);

// renderer kiri/kanan (aman terhadap jumlah kolom)
javax.swing.table.DefaultTableCellRenderer right = new javax.swing.table.DefaultTableCellRenderer();
right.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
javax.swing.table.DefaultTableCellRenderer left  = new javax.swing.table.DefaultTableCellRenderer();
left.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);

int cc = tblRiwayat.getColumnModel().getColumnCount();
if (cc > 0) tblRiwayat.getColumnModel().getColumn(0).setCellRenderer(left); // Waktu
if (cc > 1) tblRiwayat.getColumnModel().getColumn(1).setCellRenderer(left); // Kota
if (cc > 2) tblRiwayat.getColumnModel().getColumn(2).setCellRenderer(left); // Kondisi
for (int i = 3; i < Math.min(7, cc); i++) {
    tblRiwayat.getColumnModel().getColumn(i).setCellRenderer(right);        // angka kanan
}

// lebar awal 
int[] w = {220,170,260,90,80,100,110};
for (int i = 0; i < Math.min(cc, w.length); i++) {
    tblRiwayat.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
}

//auto-resize tanpa scroll
tblRiwayat.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
javax.swing.SwingUtilities.invokeLater(this::resizeRiwayatNoScroll);


// ketika jendela/scrollpane berubah ukuran, atur ulang lebar
jScrollPane1.addComponentListener(new java.awt.event.ComponentAdapter() {
    @Override public void componentResized(java.awt.event.ComponentEvent e) {
        resizeRiwayatNoScroll();
    }
});
this.addComponentListener(new java.awt.event.ComponentAdapter() {
    @Override public void componentResized(java.awt.event.ComponentEvent e) {
        resizeRiwayatNoScroll();
    }
});

    // status awal
    lblStatus.setText("Siap.");

    // --- wiring event ---
    //btnMuatFavorit.addActionListener(e -> onMuatFavorit());
    btnSimpanCSV.addActionListener(e -> onSimpanCSV());
    btnMuatCSV.addActionListener(e -> onMuatCSV());

cbFavorit.addItemListener(e -> {
    if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
        String city = e.getItem().toString();
        txtKota.setText(city);
        if (hkAutoCekSaatPilih.isSelected()) onCekCuaca();
    }
});


}
   
    
    
private static void saveTableToCsvSimple(javax.swing.JTable table, java.io.File file) throws Exception {
    try (java.io.PrintWriter pw = new java.io.PrintWriter(new java.io.OutputStreamWriter(
            new java.io.FileOutputStream(file), java.nio.charset.StandardCharsets.UTF_8))) {
        javax.swing.table.TableModel m = table.getModel();
        // header
        for (int c=0;c<m.getColumnCount();c++){
            pw.print(m.getColumnName(c));
            if (c < m.getColumnCount()-1) pw.print(',');
        }
        pw.println();
        // rows
        for (int r=0;r<m.getRowCount();r++){
            for (int c=0;c<m.getColumnCount();c++){
                String val = String.valueOf(m.getValueAt(r,c)).replace("\"","\"\"");
                pw.print("\""+val+"\"");
                if (c < m.getColumnCount()-1) pw.print(',');
            }
            pw.println();
        }
    }
}

private static void loadCsvToTableSimple(java.io.File file, javax.swing.table.DefaultTableModel model) throws Exception {
    java.util.List<String> lines = java.nio.file.Files.readAllLines(file.toPath(), java.nio.charset.StandardCharsets.UTF_8);
    if (lines.isEmpty()) return;
    model.setRowCount(0);
    for (int i=1;i<lines.size();i++){ // skip header
        String line = lines.get(i);
        java.util.List<String> cells = new java.util.ArrayList<>();
        boolean inQ=false; StringBuilder sb=new StringBuilder();
        for (int k=0;k<line.length();k++){
            char ch=line.charAt(k);
            if (ch=='"') inQ=!inQ;
            else if (ch==',' && !inQ){ cells.add(sb.toString()); sb.setLength(0); }
            else sb.append(ch);
        }
        cells.add(sb.toString());
        model.addRow(cells.toArray(new Object[0]));
    }
}

    
private void onCekCuaca() {
    String city = txtKota.getText().trim();
    if (city.isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Masukkan nama kota terlebih dahulu.");
        return;
    }
    setControlsEnabled(false);
    lblStatus.setText("Mengambil data…");

    new Thread(() -> {
        try {
            String json = svc.fetchRaw(city);
            model.WeatherData d = service.WeatherParser.parse(json);
            javax.swing.SwingUtilities.invokeLater(() -> {
                renderWeather(d);
                // tambah ke tabel
                javax.swing.table.DefaultTableModel m =
                    (javax.swing.table.DefaultTableModel) tblRiwayat.getModel();
                m.addRow(new Object[]{
                    java.time.LocalDateTime.now().toString(),
                    d.city, d.description,
                    String.format("%.0f", d.tempC),
                    String.format("%.0f", d.humidity),
                    String.format("%.1f", d.wind),
                    String.format("%.0f", d.pressure)
                });
                resizeRiwayatNoScroll();
                lblStatus.setText("OK");
            });
        } catch (Exception ex) {
            javax.swing.SwingUtilities.invokeLater(() ->
                javax.swing.JOptionPane.showMessageDialog(this, "Gagal: " + ex.getMessage())
            );
            javax.swing.SwingUtilities.invokeLater(() -> lblStatus.setText("Gagal"));
        } finally {
            javax.swing.SwingUtilities.invokeLater(() -> setControlsEnabled(true));
        }
    }).start();
}

private void renderWeather(model.WeatherData d) {
    String city = d.city;
String desc  = capitalizeId(d.description);
lblDeskripsi.setText(
    "<html><div style='text-align:center;'>"
  + html(city) + "<br>" + html(desc)
  + "</div></html>"
);

    lblTempKelembapan.setText(String.format("%.0f°C | RH %.0f%%", d.tempC, d.humidity));
    lblAnginTekanan.setText(String.format("%.1f m/s | %.0f hPa", d.wind, d.pressure));

    lblIkonCuaca.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

    javax.swing.Icon ic = loadOwmIcon(d.icon);   // coba ambil ikon dari OWM
    if (ic != null) {
        lblIkonCuaca.setIcon(ic);
        lblIkonCuaca.setText(null);              // PENTING: kosongkan teks kalau ikon ada
    } else {
        lblIkonCuaca.setIcon(null);
        lblIkonCuaca.setText(d.main);            // fallback tulisan (Clear/Clouds/Rain)
    }
}


private static String capitalizeId(String s) {
    if (s == null || s.isEmpty()) return "—";
    // kapitalisasi kata pertama sederhana
    return s.substring(0,1).toUpperCase() + s.substring(1);
}

private static String html(String s){
    if (s == null) return "";
    return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");
}


private javax.swing.Icon loadOwmIcon(String code) {
    if (code == null || code.trim().isEmpty()) return null;

    // Coba HTTPS dulu, kalau gagal jatuh ke HTTP (lebih toleran di JDK 8)
    String[] urls = {
        "https://openweathermap.org/img/wn/" + code + "@2x.png",
        "http://openweathermap.org/img/wn/"  + code + "@2x.png"
    };
    for (String u : urls) {
        try {
            javax.swing.ImageIcon ic = new javax.swing.ImageIcon(new java.net.URL(u));
            if (ic.getIconWidth() > 0) return ic;    // sukses
        } catch (Exception ignore) {}
    }
    return null;
}


private void setControlsEnabled(boolean b) {
    btnCek.setEnabled(b);
    btnTambahFavorit.setEnabled(b);
    btnMuatFavorit.setEnabled(b);
    btnSimpanCSV.setEnabled(b);
    btnMuatCSV.setEnabled(b);
    txtKota.setEnabled(b);
    cbFavorit.setEnabled(b);
}

private void onTambahFavorit() {
    String city = txtKota.getText().trim();
    if (city.isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Isi kota dulu sebelum ditambahkan ke favorit.");
        return;
    }
    try {
        util.FavoriteStore.addOne(city);
        loadFavoritesToCombo();
        cbFavorit.setSelectedItem(city);
        lblStatus.setText("Favorit disimpan.");
    } catch (Exception ex) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal simpan favorit: " + ex.getMessage());
    }
}

private void onMuatFavorit() {
    try {
        loadFavoritesToCombo();
        lblStatus.setText("Favorit dimuat.");
    } catch (Exception ex) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal muat favorit: " + ex.getMessage());
    }
}

private void loadFavoritesToCombo() throws Exception {
    java.util.List<String> favs = util.FavoriteStore.load();
    cbFavorit.removeAllItems();
    for (String s : favs) cbFavorit.addItem(s);
}


private void onSimpanCSV() {
    javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
    if (fc.showSaveDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
        java.io.File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".csv")) {
            f = new java.io.File(f.getParentFile(), f.getName() + ".csv");
        }
        try {
            // nanti akan diganti CsvUtil.saveTableToCsv(table, file)
            saveTableToCsvSimple(tblRiwayat, f);
            lblStatus.setText("Disimpan: " + f.getName());
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal simpan: " + ex.getMessage());
        }
    }
}

private void onMuatCSV() {
    javax.swing.JFileChooser fc = new javax.swing.JFileChooser();
    if (fc.showOpenDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
        java.io.File f = fc.getSelectedFile();
        try {
            loadCsvToTableSimple(f, (javax.swing.table.DefaultTableModel) tblRiwayat.getModel());
            lblStatus.setText("Dimuat: " + f.getName());
        } catch (Exception ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal muat: " + ex.getMessage());
        }
    }
}

private static String maskKey(String k) {
    if (k == null) return "(null)";
    k = k.trim();
    return k.length() <= 6 ? "******" : k.substring(0,3) + "..." + k.substring(k.length()-3);
}

private void setColWidthKeepHeader(int index, int pref) {
    javax.swing.table.TableColumn c = tblRiwayat.getColumnModel().getColumn(index);
    int min = headerWidth(index) + 8;                // jaga header tidak kepotong
    c.setMinWidth(min);
    c.setPreferredWidth(Math.max(pref, min));        // kalau pref < header, pakai header
}


private void resizeRiwayatNoScroll(){
    int viewW = jScrollPane1.getViewport().getExtentSize().width;
    if (viewW <= 0 || tblRiwayat.getColumnCount() < 7) return;

    int w0 = Math.max(220, headerWidth(0)); // Waktu
    int w1 = Math.max(170, headerWidth(1)); // Kota
    int w3 = Math.max( 90, headerWidth(3)); // Suhu(°C)
    int w4 = Math.max( 80, headerWidth(4)); // RH(%)
    int w5 = Math.max(100, headerWidth(5)); // Angin(m/s)
    int w6 = Math.max(110, headerWidth(6)); // Tekanan(hPa)

    int gaps = (tblRiwayat.getColumnCount()-1) * tblRiwayat.getIntercellSpacing().width;
    int used = w0 + w1 + w3 + w4 + w5 + w6 + gaps;

    // "Kondisi" mengisi sisa, tapi minimal selebar header/260 px
    int w2 = Math.max(Math.max(260, headerWidth(2)), viewW - used);

    setColWidthKeepHeader(0, w0);
    setColWidthKeepHeader(1, w1);
    setColWidthKeepHeader(2, w2); // Kondisi (fleksibel)
    setColWidthKeepHeader(3, w3);
    setColWidthKeepHeader(4, w4);
    setColWidthKeepHeader(5, w5);
    setColWidthKeepHeader(6, w6);

    // Paksa layout supaya langsung terapkan lebar baru
    tblRiwayat.doLayout();
    tblRiwayat.revalidate();
    tblRiwayat.repaint();
}



private int headerWidth(int colIndex){
    java.awt.Component c = tblRiwayat.getTableHeader().getDefaultRenderer()
        .getTableCellRendererComponent(
            tblRiwayat,
            tblRiwayat.getColumnModel().getColumn(colIndex).getHeaderValue(),
            false,false,0,colIndex
        );
    return c.getPreferredSize().width + 12; // margin kecil
}


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        panelNorth = new javax.swing.JPanel();
        lblKota = new javax.swing.JLabel();
        txtKota = new javax.swing.JTextField();
        cbFavorit = new javax.swing.JComboBox<>();
        btnCek = new javax.swing.JButton();
        btnTambahFavorit = new javax.swing.JButton();
        btnMuatFavorit = new javax.swing.JButton();
        panelCenter = new javax.swing.JPanel();
        pnlInfo = new javax.swing.JPanel();
        lblIkonCuaca = new javax.swing.JLabel();
        lblDeskripsi = new javax.swing.JLabel();
        lblTempKelembapan = new javax.swing.JLabel();
        lblAnginTekanan = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRiwayat = new javax.swing.JTable();
        panelSouth = new javax.swing.JPanel();
        btnSimpanCSV = new javax.swing.JButton();
        btnMuatCSV = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();
        hkAutoCekSaatPilih = new javax.swing.JCheckBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        panelNorth.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panelNorth.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        lblKota.setText("Kota");
        panelNorth.add(lblKota);

        txtKota.setColumns(14);
        txtKota.setToolTipText("Masukkan nama kota");
        panelNorth.add(txtKota);

        cbFavorit.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbFavorit.setToolTipText("Pilih kota favorit");
        panelNorth.add(cbFavorit);

        btnCek.setText("Cek");
        btnCek.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCekActionPerformed(evt);
            }
        });
        panelNorth.add(btnCek);

        btnTambahFavorit.setText("+ Favorit");
        btnTambahFavorit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTambahFavoritActionPerformed(evt);
            }
        });
        panelNorth.add(btnTambahFavorit);

        btnMuatFavorit.setText("Muat Favorit");
        panelNorth.add(btnMuatFavorit);

        getContentPane().add(panelNorth, java.awt.BorderLayout.PAGE_START);

        panelCenter.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panelCenter.setLayout(new java.awt.BorderLayout());

        pnlInfo.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        pnlInfo.setLayout(new java.awt.GridLayout(2, 2, 8, 8));

        lblIkonCuaca.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblIkonCuaca.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIkonCuaca.setText("jLabel1");
        lblIkonCuaca.setPreferredSize(new java.awt.Dimension(96, 96));
        pnlInfo.add(lblIkonCuaca);

        lblDeskripsi.setFont(new java.awt.Font("Tahoma", 1, 14)); // NOI18N
        lblDeskripsi.setText("jLabel2");
        pnlInfo.add(lblDeskripsi);

        lblTempKelembapan.setText("jLabel3");
        pnlInfo.add(lblTempKelembapan);

        lblAnginTekanan.setText("jLabel4");
        pnlInfo.add(lblAnginTekanan);

        panelCenter.add(pnlInfo, java.awt.BorderLayout.CENTER);

        jScrollPane1.setPreferredSize(new java.awt.Dimension(100, 180));

        tblRiwayat.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblRiwayat);

        panelCenter.add(jScrollPane1, java.awt.BorderLayout.PAGE_START);

        getContentPane().add(panelCenter, java.awt.BorderLayout.CENTER);

        panelSouth.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));

        btnSimpanCSV.setText("Simpan CSV");
        panelSouth.add(btnSimpanCSV);

        btnMuatCSV.setText("Muat CSV");
        panelSouth.add(btnMuatCSV);

        lblStatus.setText("Siap");
        panelSouth.add(lblStatus);

        hkAutoCekSaatPilih.setText("Auto cek");
        panelSouth.add(hkAutoCekSaatPilih);

        getContentPane().add(panelSouth, java.awt.BorderLayout.PAGE_END);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCekActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCekActionPerformed
onCekCuaca();        // TODO add your handling code here:
    }//GEN-LAST:event_btnCekActionPerformed

    private void btnTambahFavoritActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahFavoritActionPerformed
onTambahFavorit();        // TODO add your handling code here:
    }//GEN-LAST:event_btnTambahFavoritActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(WeatherAppFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(WeatherAppFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(WeatherAppFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(WeatherAppFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new WeatherAppFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCek;
    private javax.swing.JButton btnMuatCSV;
    private javax.swing.JButton btnMuatFavorit;
    private javax.swing.JButton btnSimpanCSV;
    private javax.swing.JButton btnTambahFavorit;
    private javax.swing.JComboBox<String> cbFavorit;
    private javax.swing.JCheckBox hkAutoCekSaatPilih;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblAnginTekanan;
    private javax.swing.JLabel lblDeskripsi;
    private javax.swing.JLabel lblIkonCuaca;
    private javax.swing.JLabel lblKota;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblTempKelembapan;
    private javax.swing.JPanel panelCenter;
    private javax.swing.JPanel panelNorth;
    private javax.swing.JPanel panelSouth;
    private javax.swing.JPanel pnlInfo;
    private javax.swing.JTable tblRiwayat;
    private javax.swing.JTextField txtKota;
    // End of variables declaration//GEN-END:variables
}
