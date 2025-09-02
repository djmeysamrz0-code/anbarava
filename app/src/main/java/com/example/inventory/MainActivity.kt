package com.example.inventory

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.inventory.db.Repository
import com.example.inventory.model.InventoryItem
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : AppCompatActivity() {
    private lateinit var repo: Repository
    private lateinit var adapter: InventoryAdapter

    private val pickFile = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri = result.data?.data
            uri?.let { importFromUri(it) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        repo = Repository(applicationContext)
        adapter = InventoryAdapter(mutableListOf())
        findViewById<RecyclerView>(R.id.recycler).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
        findViewById<Button>(R.id.btnImport).setOnClickListener { openFilePicker() }
        findViewById<Button>(R.id.btnClear).setOnClickListener {
            lifecycleScope.launch {
                repo.clearAll()
                loadData()
            }
        }
        loadData()
    }

    private fun openFilePicker() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("text/csv", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/vnd.ms-excel"))
        }
        pickFile.launch(i)
    }

    private fun importFromUri(uri: Uri) {
        lifecycleScope.launch {
            try {
                val name = queryName(uri)
                if (name != null && name.endsWith(".csv", true)) {
                    val items = parseCsv(uri)
                    repo.insertAll(items)
                    Toast.makeText(this@MainActivity, "Imported ${'$'}{items.size} rows", Toast.LENGTH_SHORT).show()
                } else {
                    val items = parseCsv(uri)
                    if (items.isNotEmpty()) {
                        repo.insertAll(items)
                        Toast.makeText(this@MainActivity, "Imported ${'$'}{items.size} rows", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@MainActivity, "Unsupported file. For .xlsx add Apache POI dependency and implement xlsx parsing.", Toast.LENGTH_LONG).show()
                    }
                }
                loadData()
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this@MainActivity, "Import failed: ${'$'}{e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun queryName(uri: Uri): String? {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst()) return cursor.getString(nameIndex)
        }
        return null
    }

    private suspend fun loadData() {
        val list = repo.getAll()
        adapter.updateList(list)
    }

    private fun parseCsv(uri: Uri): List<InventoryItem> {
        val res = mutableListOf<InventoryItem>()
        contentResolver.openInputStream(uri)?.use { input ->
            BufferedReader(InputStreamReader(input)).use { br ->
                var first = true
                br.lineSequence().forEach { line ->
                    if (first) { first = false; if (line.contains("name", true) || line.contains("sku", true)) return@forEach }
                    val cols = line.split(',')
                    if (cols.size >= 3) {
                        val sku = cols[0].trim()
                        val name = cols[1].trim()
                        val count = cols[2].trim().toIntOrNull() ?: 0
                        res.add(InventoryItem(sku = sku, name = name, count = count))
                    }
                }
            }
        }
        return res
    }
}
