package com.example.dndrentalmobil

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var homeLayout: LinearLayout
    private lateinit var detailLayout: LinearLayout
    private lateinit var paymentLayout: LinearLayout

    private var selectedCarName = ""
    private var selectedCarDesc = ""
    private var selectedCarPrice = 0

    private var carImageUri: Uri? = null
    private var ktpImageUri: Uri? = null

    private val PICK_CAR_IMAGE = 1
    private val PICK_KTP_IMAGE = 2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inisialisasi layout
        homeLayout = findViewById(R.id.homeLayout)
        detailLayout = findViewById(R.id.detailLayout)
        paymentLayout = findViewById(R.id.paymentLayout)

        // Setup home section
        setupHomeSection()

        // Setup detail section
        setupDetailSection()

        // Setup payment section
        setupPaymentSection()

        // Tampilkan home section
        showHome()
    }

    private fun setupHomeSection() {
        // Avanza
        findViewById<LinearLayout>(R.id.cardAvanza).setOnClickListener {
            showDetail("Avanza", "Mobil keluarga nyaman untuk perjalanan jauh.", 150000)
        }

        // Xenia
        findViewById<LinearLayout>(R.id.cardXenia).setOnClickListener {
            showDetail("Xenia", "Mobil MPV dengan ruang kargo luas.", 140000)
        }

        // Alphard
        findViewById<LinearLayout>(R.id.cardAlphard).setOnClickListener {
            showDetail("Alphard", "Mobil mewah untuk acara spesial.", 500000)
        }

        // Elf
        findViewById<LinearLayout>(R.id.cardElf).setOnClickListener {
            showDetail("Elf", "Mobil van untuk transportasi barang.", 200000)
        }

        // Ertiga
        findViewById<LinearLayout>(R.id.cardErtiga).setOnClickListener {
            showDetail("Ertiga", "Mobil kompak dengan desain modern.", 160000)
        }
    }

    private fun setupDetailSection() {
        val btnUploadImage: Button = findViewById(R.id.btnUploadImage)
        val btnSewaSekarang: Button = findViewById(R.id.btnSewaSekarang)
        val btnKembaliDetail: Button = findViewById(R.id.btnKembaliDetail)

        btnUploadImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, PICK_CAR_IMAGE)
        }

        btnSewaSekarang.setOnClickListener {
            showPayment()
        }

        btnKembaliDetail.setOnClickListener {
            showHome()
        }
    }

    private fun setupPaymentSection() {
        val btnUploadKTP: Button = findViewById(R.id.btnUploadKTP)
        val btnBayarSekarang: Button = findViewById(R.id.btnBayarSekarang)
        val btnKembaliPayment: Button = findViewById(R.id.btnKembaliPayment)
        val etDuration: EditText = findViewById(R.id.etDuration)

        btnUploadKTP.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, PICK_KTP_IMAGE)
        }

        etDuration.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                calculateTotal()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        btnBayarSekarang.setOnClickListener {
            processPayment()
        }

        btnKembaliPayment.setOnClickListener {
            showDetail(selectedCarName, selectedCarDesc, selectedCarPrice)
        }
    }

    private fun showDetail(name: String, description: String, price: Int) {
        selectedCarName = name
        selectedCarDesc = description
        selectedCarPrice = price

        findViewById<TextView>(R.id.tvDetailTitle).text = name
        findViewById<TextView>(R.id.tvDetailDescription).text = description
        findViewById<TextView>(R.id.tvDetailPrice).text = formatRupiah(price) + "/hari"

        // Reset image
        findViewById<ImageView>(R.id.ivDetailImage).setImageResource(0)
        carImageUri = null

        homeLayout.visibility = LinearLayout.GONE
        detailLayout.visibility = LinearLayout.VISIBLE
        paymentLayout.visibility = LinearLayout.GONE
    }

    private fun showPayment() {
        findViewById<TextView>(R.id.tvPaymentCarName).text = "Mobil: $selectedCarName"
        findViewById<TextView>(R.id.tvPaymentCarPrice).text = "Harga: ${formatRupiah(selectedCarPrice)}/hari"

        calculateTotal()

        detailLayout.visibility = LinearLayout.GONE
        paymentLayout.visibility = LinearLayout.VISIBLE
    }

    private fun showHome() {
        homeLayout.visibility = LinearLayout.VISIBLE
        detailLayout.visibility = LinearLayout.GONE
        paymentLayout.visibility = LinearLayout.GONE
    }

    private fun calculateTotal() {
        val durationStr = findViewById<EditText>(R.id.etDuration).text.toString()
        val duration = if (durationStr.isNotEmpty()) durationStr.toInt() else 1
        val total = selectedCarPrice * duration

        findViewById<TextView>(R.id.tvTotalPrice).text = formatRupiah(total)

        val startDate = findViewById<EditText>(R.id.etStartDate).text.toString()
        val method = findViewById<Spinner>(R.id.spinnerPaymentMethod).selectedItem?.toString() ?: ""

        val summary = """
            Mobil: $selectedCarName
            Harga per Hari: ${formatRupiah(selectedCarPrice)}
            Durasi: $duration hari
            Tanggal Mulai: ${if (startDate.isNotEmpty()) startDate else "Belum dipilih"}
            Metode Pembayaran: ${if (method.isNotEmpty()) method else "Belum dipilih"}
        """.trimIndent()

        findViewById<TextView>(R.id.tvSummaryDetails).text = summary
    }

    private fun processPayment() {
        val name = findViewById<EditText>(R.id.etName).text.toString()
        val email = findViewById<EditText>(R.id.etEmail).text.toString()
        val address = findViewById<EditText>(R.id.etAddress).text.toString()
        val startDate = findViewById<EditText>(R.id.etStartDate).text.toString()
        val duration = findViewById<EditText>(R.id.etDuration).text.toString()
        val method = findViewById<Spinner>(R.id.spinnerPaymentMethod).selectedItem?.toString()

        if (name.isEmpty() || email.isEmpty() || address.isEmpty() ||
            startDate.isEmpty() || duration.isEmpty() || method.isNullOrEmpty() || ktpImageUri == null) {
            Toast.makeText(this, "Harap isi semua data dengan lengkap, termasuk upload KTP/KK.", Toast.LENGTH_LONG).show()
        } else {
            val total = findViewById<TextView>(R.id.tvTotalPrice).text.toString()
            Toast.makeText(this, "Pembayaran berhasil untuk $name! Total: Rp $total. Terima kasih telah menyewa $selectedCarName. KTP/KK telah diupload untuk verifikasi.", Toast.LENGTH_LONG).show()

            // Reset form
            clearForms()
            showHome()
        }
    }

    private fun clearForms() {
        findViewById<EditText>(R.id.etName).text.clear()
        findViewById<EditText>(R.id.etEmail).text.clear()
        findViewById<EditText>(R.id.etAddress).text.clear()
        findViewById<EditText>(R.id.etStartDate).text.clear()
        findViewById<EditText>(R.id.etDuration).setText("1")
        findViewById<Spinner>(R.id.spinnerPaymentMethod).setSelection(0)
        findViewById<ImageView>(R.id.ivKtpPreview).setImageResource(0)
        ktpImageUri = null
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK && data != null) {
            when (requestCode) {
                PICK_CAR_IMAGE -> {
                    carImageUri = data.data
                    findViewById<ImageView>(R.id.ivDetailImage).setImageURI(carImageUri)
                }
                PICK_KTP_IMAGE -> {
                    ktpImageUri = data.data
                    findViewById<ImageView>(R.id.ivKtpPreview).setImageURI(ktpImageUri)
                }
            }
        }
    }

    private fun formatRupiah(amount: Int): String {
        val localeID = Locale("in", "ID")
        val formatter = NumberFormat.getCurrencyInstance(localeID)
        return formatter.format(amount).replace("Rp", "Rp ")
    }
}