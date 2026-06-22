package com.example.paymentprocessapplication

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.ContextMenu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.journeyapps.barcodescanner.BarcodeEncoder
import com.google.zxing.BarcodeFormat
import android.speech.tts.TextToSpeech
import java.util.Locale

class MainActivity : AppCompatActivity() {
    lateinit var textToSpeech: TextToSpeech
    lateinit var paymentText: TextView
    lateinit var payButton: Button
    lateinit var amountEditText: EditText

    lateinit var qrButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        qrButton = findViewById(R.id.qrButton)
        amountEditText = findViewById(R.id.amount)

        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech.language = Locale.US
            }
        }

        paymentText = findViewById(R.id.tvPayment)
        payButton = findViewById(R.id.payButton)

        // Register TextView for Context Menu
        registerForContextMenu(paymentText)

        payButton.setOnClickListener {
            Toast.makeText(this, "Payment Successful", Toast.LENGTH_SHORT).show()

            textToSpeech.speak(
                "Your payment is successful",
                TextToSpeech.QUEUE_FLUSH,
                null,
                null
            )
        }
        qrButton.setOnClickListener {

            val qrImage = findViewById<ImageView>(R.id.qrImage)
            val amount = amountEditText.text.toString()

            val barcodeEncoder = BarcodeEncoder()
            val bitmap = barcodeEncoder.encodeBitmap(
                "upi://pay?pa=9625636326@ptyes&pn=ONKAR SHUKLA&am=$amount&cu=INR",
                BarcodeFormat.QR_CODE,
                400,
                400
            )

            qrImage.setImageBitmap(bitmap)
            qrImage.visibility = View.VISIBLE

            Toast.makeText(this,"Scan QR to Pay",Toast.LENGTH_SHORT).show()
        }
    }


    // Create Context Menu
    override fun onCreateContextMenu(
        menu: ContextMenu?,
        v: View?,
        menuInfo: ContextMenu.ContextMenuInfo?
    ) {
        super.onCreateContextMenu(menu, v, menuInfo)

        menuInflater.inflate(R.menu.payment_menu, menu)
        menu?.setHeaderTitle("Select Payment Method")
    }

    // Handle Menu Click
    override fun onContextItemSelected(item: MenuItem): Boolean {

        when(item.itemId) {

            R.id.upi -> {
                Toast.makeText(this,"UPI Payment Selected",Toast.LENGTH_SHORT).show()
            }

            R.id.credit -> {
                Toast.makeText(this,"Credit Card Selected",Toast.LENGTH_SHORT).show()
            }

            R.id.debit -> {
                Toast.makeText(this,"Debit Card Selected",Toast.LENGTH_SHORT).show()
            }

            R.id.netbanking -> {
                Toast.makeText(this,"Net Banking Selected",Toast.LENGTH_SHORT).show()
            }

            R.id.qr -> {

                val qrImage = findViewById<ImageView>(R.id.qrImage)

                qrImage.setImageResource(R.drawable.myqr)

                qrImage.visibility = View.VISIBLE

                Toast.makeText(this, "Scan QR to Pay", Toast.LENGTH_SHORT).show()
            }
        }

        return super.onContextItemSelected(item)
    }

    override fun onDestroy() {
        if (::textToSpeech.isInitialized) {
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
        super.onDestroy()
    }
}
