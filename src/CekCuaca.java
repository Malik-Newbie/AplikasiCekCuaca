import org.json.JSONObject;
import javax.swing.ImageIcon;
import java.io.IOException;
import javax.swing.table.DefaultTableModel; 
import java.io.*;
import java.util.Vector;
import java.net.URL;
import java.net.HttpURLConnection;
import java.io.File;
import javax.swing.JOptionPane;


public class CekCuaca extends javax.swing.JFrame {  
    

    private final String API_KEY = "7562264b1c54d22b9a13e619254bd0b4";
    private DefaultTableModel tableModel;

    public String fetchWeatherData(String kota, String apiKey) {
    // Ganti spasi dengan + atau %20 untuk URL yang valid
    String cityQuery = kota.replaceAll(" ", "+");
    
    // Konstruksi URL lengkap
    String urlString = "http://api.openweathermap.org/data/2.5/weather?q=" + cityQuery + "&appid=" + apiKey + "&units=metric";
    StringBuilder jsonResponse = new StringBuilder();

    try {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET"); 
        conn.connect();

        int responseCode = conn.getResponseCode();
        
        if (responseCode != 200) {
            // Jika response 404, kota mungkin tidak ditemukan
            if (responseCode == 404) {
                System.err.println("Gagal mengambil data cuaca: Kota tidak ditemukan.");
                return null; 
            }
            throw new RuntimeException("Error HTTP Response Code: " + responseCode);
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String line;
        
        while ((line = reader.readLine()) != null) {
            jsonResponse.append(line);
        }
        reader.close();
        conn.disconnect();
        
    } catch (Exception e) {
        System.err.println("Gagal mengambil data cuaca: " + e.getMessage());
        return null; 
    }
    return jsonResponse.toString();
}

    // Method ini tidak dipanggil di mana pun, tetapi dibiarkan untuk saat ini.
    public void cekCuacaUntukPelaihari() {
        String rawJson = fetchWeatherData("Pelaihari", API_KEY);
        parseAndDisplay(rawJson);
    }

    public void parseAndDisplay(String jsonString) {
    if (jsonString == null) {
        // Tampilkan pesan error di GUI (Misalnya, jika kota tidak ditemukan atau koneksi gagal)
        lblKondisiCuaca.setText("Gagal mendapatkan data cuaca. Cek koneksi atau nama kota.");
        lblSuhu.setText("-");
        lblKelembaban.setText("-");
        lblIconCuaca.setIcon(null);
        lblIconCuaca.setText("No Data");
        return;
    }

    try {
        JSONObject data = new JSONObject(jsonString);

        // --- Logika Program 2: Parsing Data ---
        
        // Nama Kota
        String kota = data.getString("name");
        
        // Data Suhu (Main)
        JSONObject main = data.getJSONObject("main");
        double suhu = main.getDouble("temp");
        double kelembaban = main.getDouble("humidity");
        
        // Data Kondisi Cuaca (Weather Array)
        JSONObject weather = data.getJSONArray("weather").getJSONObject(0);
        String deskripsi = weather.getString("description"); 
        String iconCode = weather.getString("icon"); // Kode ikon (misal: '01d', '04n')

        // --- Logika Program 2: Tampilan Data ---

        lblKondisiCuaca.setText(kota + ": " + deskripsi.toUpperCase());
        lblSuhu.setText(String.format("%.1f °C", suhu));
        lblKelembaban.setText(String.format("%.0f %%", kelembaban));

        // --- Logika Program 3: Penampilan Gambar ---
        aturIkonCuaca(iconCode); 
        tambahkanKeRiwayat(kota, suhu, kelembaban, deskripsi);

    } catch (Exception e) {
        e.printStackTrace();
        lblKondisiCuaca.setText("Error saat mengolah data.");
        lblSuhu.setText("-");
        lblKelembaban.setText("-");
        lblIconCuaca.setIcon(null);
        lblIconCuaca.setText("Error");
    }
    }

    private void aturIkonCuaca(String iconCode) {
    try {
        // Path ke ikon di dalam folder resources proyek Anda
        String path = "/icons/" + iconCode + ".png"; 
        
        // Muat gambar dari path sumber daya
        URL iconURL = getClass().getResource(path);
        
        if (iconURL != null) {
            ImageIcon icon = new ImageIcon(iconURL);
            lblIconCuaca.setIcon(icon); 
            lblIconCuaca.setText(""); // Hapus teks jika ikon berhasil dimuat
        } else {
            lblIconCuaca.setText("Icon Not Found");
            lblIconCuaca.setIcon(null);
            System.err.println("Icon file tidak ditemukan di: " + path);
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}
   
    public CekCuaca() {
        initComponents();
        inisialisasiJTable();
    }

    private void inisialisasiJTable() {
    String[] columnNames = {"Kota", "Suhu (°C)", "Kelembaban (%)", "Kondisi", "Waktu Cek"};
    tableModel = new DefaultTableModel(columnNames, 0); // Inisialisasi di sini
    tblRiwayatCuaca.setModel(tableModel);
}   
    // Method untuk menambahkan data ke JTable (panggil setelah parseAndDisplay sukses)
private void tambahkanKeRiwayat(String kota, double suhu, double kelembaban, String deskripsi) {
    // Ambil waktu saat ini
    String waktuCek = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
    
    // Buat baris data baru
    Vector<Object> row = new Vector<>();
    row.add(kota);
    row.add(String.format("%.1f", suhu));
    row.add(String.format("%.0f", kelembaban));
    row.add(deskripsi);
    row.add(waktuCek);
    
    // Tambahkan baris ke model tabel
    tableModel.addRow(row);
}

// **Penting:** Panggil method ini di akhir method parseAndDisplay Anda
// Contoh di dalam parseAndDisplay setelah data diekstrak:
// tambahkanKeRiwayat(kota, suhu, kelembaban, deskripsi);
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        cmbLokasi = new javax.swing.JComboBox<>();
        txtKotaBaru = new javax.swing.JTextField();
        btnCekCuaca = new javax.swing.JButton();
        btnSimpanFavorit = new javax.swing.JButton();
        lblKondisiCuaca = new javax.swing.JLabel();
        lblSuhu = new javax.swing.JLabel();
        lblIconCuaca = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRiwayatCuaca = new javax.swing.JTable();
        btnSimpanCSV = new javax.swing.JButton();
        btnMuatCSV = new javax.swing.JButton();
        lblKelembaban = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        btnKeluar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        cmbLokasi.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Banjarmasin", "Banjarbaru", "Pelaihari" }));
        cmbLokasi.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbLokasiItemStateChanged(evt);
            }
        });
        cmbLokasi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbLokasiActionPerformed(evt);
            }
        });

        txtKotaBaru.setText("Masukkan Kota Anda");

        btnCekCuaca.setText("Lihat Cuaca");
        btnCekCuaca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCekCuacaActionPerformed(evt);
            }
        });

        btnSimpanFavorit.setText("Tambahkan Favorit ");
        btnSimpanFavorit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanFavoritActionPerformed(evt);
            }
        });

        lblKondisiCuaca.setText("...");

        lblSuhu.setText(".... C");
        lblSuhu.setToolTipText("");

        lblIconCuaca.setText(" ...");

        tblRiwayatCuaca.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblRiwayatCuaca);

        btnSimpanCSV.setText("Simpan Data");
        btnSimpanCSV.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanCSVActionPerformed(evt);
            }
        });

        btnMuatCSV.setText("Muat Data");
        btnMuatCSV.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMuatCSVActionPerformed(evt);
            }
        });

        lblKelembaban.setText("..... %");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        jLabel1.setText("Aplikasi Cek Cuaca Sederhana");

        btnKeluar.setText("Keluar");
        btnKeluar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnKeluarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 603, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 53, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnSimpanCSV, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnMuatCSV, javax.swing.GroupLayout.PREFERRED_SIZE, 98, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(67, 67, 67))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(cmbLokasi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(44, 44, 44)
                                .addComponent(btnSimpanFavorit))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtKotaBaru, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblKondisiCuaca, javax.swing.GroupLayout.PREFERRED_SIZE, 208, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(7, 7, 7)
                                        .addComponent(btnCekCuaca))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(22, 22, 22)
                                        .addComponent(lblIconCuaca, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(183, 183, 183)
                                .addComponent(lblKelembaban)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblSuhu, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 252, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnKeluar))
                .addGap(256, 256, 256))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbLokasi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSimpanFavorit)
                    .addComponent(btnKeluar))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtKotaBaru, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCekCuaca))
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKondisiCuaca)
                    .addComponent(lblSuhu)
                    .addComponent(lblIconCuaca)
                    .addComponent(lblKelembaban))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnSimpanCSV)
                        .addGap(18, 18, 18)
                        .addComponent(btnMuatCSV)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addContainerGap(14, Short.MAX_VALUE)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCekCuacaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCekCuacaActionPerformed
       String kota;
    
    // Prioritaskan kota dari JTextField jika ada isinya
    if (!txtKotaBaru.getText().trim().isEmpty() && 
        !txtKotaBaru.getText().trim().equals("Masukkan Kota Anda")) { 
        kota = txtKotaBaru.getText().trim();
    } else {
        // Ambil kota dari JComboBox
        Object selectedItem = cmbLokasi.getSelectedItem();
        kota = (selectedItem != null) ? selectedItem.toString() : "";
    }
    
    if (kota.isEmpty()) {
        JOptionPane.showMessageDialog(this,
                "Silakan masukkan nama kota atau pilih dari daftar.", "Error",
                JOptionPane.ERROR_MESSAGE);
        return;
    }
    
    // Panggil Logika Program 1 untuk mengambil JSON
    String rawJson = fetchWeatherData(kota, API_KEY);
    
    // **FIX: Panggil Logika Program 2 dan 3 untuk memproses dan menampilkan data**
    parseAndDisplay(rawJson);
    }//GEN-LAST:event_btnCekCuacaActionPerformed

    private void cmbLokasiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbLokasiActionPerformed
        
    }//GEN-LAST:event_cmbLokasiActionPerformed

    private void cmbLokasiItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbLokasiItemStateChanged
           // Pastikan ini adalah event SELEKSI (bukan DESELEKSI)
    if (evt.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
        String kota = evt.getItem().toString();
        
        // Panggil Logika Program 1 & 2 & 3
        String rawJson = fetchWeatherData(kota, API_KEY);
        parseAndDisplay(rawJson);
    }
    }//GEN-LAST:event_cmbLokasiItemStateChanged

    private void btnSimpanFavoritActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanFavoritActionPerformed
    String kotaBaru = txtKotaBaru.getText().trim();
    
    if (!kotaBaru.isEmpty() && !kotaBaru.equals("Masukkan Kota Anda")) {
        // Mendapatkan model dari JComboBox
        javax.swing.DefaultComboBoxModel<String> model = 
                (javax.swing.DefaultComboBoxModel<String>) cmbLokasi.getModel();
        
        // Cek apakah kota sudah ada di daftar
        boolean isExist = false;
        for (int i = 0; i < model.getSize(); i++) {
            if (model.getElementAt(i).equalsIgnoreCase(kotaBaru)) {
                isExist = true;
                break;
            }
        }
        
        if (!isExist) {
            // Tambahkan kota ke JComboBox
            model.addElement(kotaBaru);
            
            // Opsional: Langsung pilih kota yang baru ditambahkan
            cmbLokasi.setSelectedItem(kotaBaru);
            
            // Kosongkan JTextField setelah disimpan
            txtKotaBaru.setText("");
            
            JOptionPane.showMessageDialog(this, 
                    "Kota " + kotaBaru + " berhasil ditambahkan ke favorit.", "Sukses", 
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
             JOptionPane.showMessageDialog(this, 
                    "Kota " + kotaBaru + " sudah ada dalam daftar favorit.", "Peringatan", 
                    JOptionPane.WARNING_MESSAGE);
        }
    } else {
        JOptionPane.showMessageDialog(this, 
                "Masukkan nama kota di kolom input terlebih dahulu.", "Error", 
                JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_btnSimpanFavoritActionPerformed

    private void btnSimpanCSVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanCSVActionPerformed
    // **FIX: Logic ini menggantikan deklarasi method yang salah**
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        fileChooser.setDialogTitle("Simpan Data Cuaca ke CSV/Teks");

        // Menyarankan nama file default
        fileChooser.setSelectedFile(new File("riwayat_cuaca.csv"));

        int userSelection = fileChooser.showSaveDialog(this);

        if (userSelection == javax.swing.JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            // Pastikan ekstensi .csv ditambahkan jika tidak ada
            if (!fileToSave.getAbsolutePath().toLowerCase().endsWith(".csv") && 
                !fileToSave.getAbsolutePath().toLowerCase().endsWith(".txt")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".csv");
            }
            
            try (FileWriter fw = new FileWriter(fileToSave);
                 BufferedWriter bw = new BufferedWriter(fw)) {

                // Tulis Header Kolom
                for (int i = 0; i < tableModel.getColumnCount(); i++) {
                    bw.write(tableModel.getColumnName(i) + (i == tableModel.getColumnCount() - 1 ? "" : ","));
                }
                bw.newLine();

                // Tulis Data Baris
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    for (int j = 0; j < tableModel.getColumnCount(); j++) {
                        // Pastikan null ditangani dan data dipisahkan koma
                        Object value = tableModel.getValueAt(i, j);
                        // Mengganti koma dalam data dengan spasi jika ada, untuk mencegah masalah CSV
                        String formattedValue = (value == null ? "" : value.toString()).replace(",", " ");
                        bw.write(formattedValue + (j == tableModel.getColumnCount() - 1 ? "" : ","));
                    }
                    bw.newLine();
                }

                JOptionPane.showMessageDialog(this,
                        "Data berhasil disimpan ke " + fileToSave.getAbsolutePath(), "Sukses",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (IOException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Error saat menyimpan file: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btnSimpanCSVActionPerformed

    private void btnMuatCSVActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMuatCSVActionPerformed
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
    fileChooser.setDialogTitle("Muat Data Cuaca dari CSV/Teks");
    
    int userSelection = fileChooser.showOpenDialog(this);
    
    if (userSelection == javax.swing.JFileChooser.APPROVE_OPTION) {
        File fileToLoad = fileChooser.getSelectedFile();
        
        // Kosongkan tabel saat ini sebelum memuat data baru
        tableModel.setRowCount(0); 
        
        try (FileReader fr = new FileReader(fileToLoad);
             BufferedReader br = new BufferedReader(fr)) {
            
            String line;
            boolean isHeader = true;
            
            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    // Abaikan baris header
                    isHeader = false;
                    continue; 
                }
                
                // Pisahkan data berdasarkan koma (asumsi CSV)
                String[] data = line.split(",");
                
                // Tambahkan data ke JTable jika jumlah kolom sesuai
                if (data.length == tableModel.getColumnCount()) {
                    tableModel.addRow(data);
                }
            }
            
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Data berhasil dimuat dari " + fileToLoad.getAbsolutePath(), "Sukses", 
                javax.swing.JOptionPane.INFORMATION_MESSAGE);
            
        } catch (IOException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Error saat memuat file: " + ex.getMessage(), "Error", 
                javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
    }//GEN-LAST:event_btnMuatCSVActionPerformed

    private void btnKeluarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnKeluarActionPerformed
        System.exit(0);
    }//GEN-LAST:event_btnKeluarActionPerformed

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
            java.util.logging.Logger.getLogger(CekCuaca.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CekCuaca.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CekCuaca.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CekCuaca.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CekCuaca().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCekCuaca;
    private javax.swing.JButton btnKeluar;
    private javax.swing.JButton btnMuatCSV;
    private javax.swing.JButton btnSimpanCSV;
    private javax.swing.JButton btnSimpanFavorit;
    private javax.swing.JComboBox<String> cmbLokasi;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblIconCuaca;
    private javax.swing.JLabel lblKelembaban;
    private javax.swing.JLabel lblKondisiCuaca;
    private javax.swing.JLabel lblSuhu;
    private javax.swing.JTable tblRiwayatCuaca;
    private javax.swing.JTextField txtKotaBaru;
    // End of variables declaration//GEN-END:variables
}
