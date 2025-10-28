package com.yildiz.post4

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView // Import untuk TextView Daftar Warga Negara
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputEditText
import android.widget.AutoCompleteTextView

class MainActivity : AppCompatActivity() {

    // ----------------------------------------------------
    // DEKLARASI SEMUA VIEWS YANG AKAN DIGUNAKAN
    // ----------------------------------------------------
    private lateinit var etNamaLengkap: TextInputEditText
    private lateinit var etNik: TextInputEditText
    private lateinit var etKabupaten: TextInputEditText // Tambahan
    private lateinit var etKecamatan: TextInputEditText // Tambahan
    private lateinit var etDesa: TextInputEditText      // Tambahan
    private lateinit var etRt: TextInputEditText        // Tambahan
    private lateinit var etRw: TextInputEditText        // Tambahan

    private lateinit var rgJenisKelamin: RadioGroup
    private lateinit var actvStatusPernikahan: AutoCompleteTextView
    private lateinit var btnSimpanData: Button
    private lateinit var btnResetData: Button
    private lateinit var tvDaftarList: TextView          // TextView untuk daftar yang disimpan

    // Variabel untuk menyimpan semua data warga yang sudah tersimpan
    private var dataWargaList: MutableList<String> = mutableListOf()
    private var nomorUrut: Int = 1 // Untuk penomoran di daftar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // ----------------------------------------------------
        // 1. INISIALISASI VIEWS DENGAN findViewById
        // ----------------------------------------------------
        etNamaLengkap = findViewById(R.id.et_nama_lengkap)
        etNik = findViewById(R.id.et_nik)
        etKabupaten = findViewById(R.id.et_kabupaten)
        etKecamatan = findViewById(R.id.et_kecamatan)
        etDesa = findViewById(R.id.et_desa)
        etRt = findViewById(R.id.et_rt)
        etRw = findViewById(R.id.et_rw)

        rgJenisKelamin = findViewById(R.id.rg_jenis_kelamin)
        actvStatusPernikahan = findViewById(R.id.actv_status_pernikahan)
        btnSimpanData = findViewById(R.id.btn_simpan_data)
        btnResetData = findViewById(R.id.btn_reset_data)
        tvDaftarList = findViewById(R.id.tv_daftar_list) // Pastikan ID ini ada di XML

        // Penyesuaian Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 2. Setup Logika
        setupStatusPernikahanDropdown()
        setupButtonListeners()
    }

    private fun setupStatusPernikahanDropdown() {
        val statusPernikahanArray = resources.getStringArray(R.array.status_pernikahan_array)
        val arrayAdapter = ArrayAdapter(
            this,
            R.layout.dropdown_item,
            statusPernikahanArray
        )
        actvStatusPernikahan.setAdapter(arrayAdapter)
        actvStatusPernikahan.setText(statusPernikahanArray[0], false)
    }

    private fun setupButtonListeners() {
        btnSimpanData.setOnClickListener {
            simpanDataWarga() // Panggil fungsi simpan yang baru
        }

        btnResetData.setOnClickListener {
            resetForm() // Panggil fungsi reset
        }
    }

    // ----------------------------------------------------
    // FUNGSI UTAMA: SIMPAN DATA
    // ----------------------------------------------------
    private fun simpanDataWarga() {
        // Ambil data dari input fields
        val namaLengkap = etNamaLengkap.text.toString().trim()
        val nik = etNik.text.toString().trim()
        val kabupaten = etKabupaten.text.toString().trim()
        val kecamatan = etKecamatan.text.toString().trim()
        val desa = etDesa.text.toString().trim()
        val rt = etRt.text.toString().trim()
        val rw = etRw.text.toString().trim()
        val statusPernikahan = actvStatusPernikahan.text.toString()

        // 1. Validasi: Periksa apakah semua field terisi
        if (namaLengkap.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() || kecamatan.isEmpty() ||
            desa.isEmpty() || rt.isEmpty() || rw.isEmpty() || rgJenisKelamin.checkedRadioButtonId == -1) {

            Toast.makeText(this, "Semua data harus diisi!", Toast.LENGTH_LONG).show()
            return
        }

        // Ambil Jenis Kelamin
        val selectedGenderId = rgJenisKelamin.checkedRadioButtonId
        val jenisKelamin = if (selectedGenderId == R.id.rb_laki_laki) "Laki-Laki" else "Perempuan"

        // 2. Format Data Baru Sesuai Tampilan Gambar
        val dataBaru = """
            $nomorUrut. $namaLengkap ($jenisKelamin) - $statusPernikahan
            NIK: $nik
            Alamat: RT $rt/RW $rw, $desa, $kecamatan, $kabupaten
        """.trimIndent()

        // 3. Tambahkan data ke List dan Tingkatkan Nomor Urut
        dataWargaList.add(dataBaru)
        nomorUrut++

        // 4. Update Tampilan Daftar Warga Negara
        // Gabungkan semua item dalam list dengan dua baris baru (\n\n) sebagai pemisah
        tvDaftarList.text = dataWargaList.joinToString(separator = "\n\n")

        Toast.makeText(this, "Data $namaLengkap berhasil disimpan!", Toast.LENGTH_SHORT).show()

        // Opsional: resetForm()
    }

    // ----------------------------------------------------
    // FUNGSI TAMBAHAN: RESET FORM
    // ----------------------------------------------------
    private fun resetForm() {
        // Hapus input field
        etNamaLengkap.setText("")
        etNik.setText("")
        etKabupaten.setText("")
        etKecamatan.setText("")
        etDesa.setText("")
        etRt.setText("")
        etRw.setText("")

        // Hapus radio button dan reset dropdown
        rgJenisKelamin.clearCheck()
        val defaultStatus = resources.getStringArray(R.array.status_pernikahan_array)[0]
        actvStatusPernikahan.setText(defaultStatus, false)

        // Hapus/Reset Daftar Warga Negara
        dataWargaList.clear()
        nomorUrut = 1
        tvDaftarList.text = "Belum ada data warga yang tersimpan."

        Toast.makeText(this, "Formulir dan Daftar telah di-reset.", Toast.LENGTH_SHORT).show()
    }
}