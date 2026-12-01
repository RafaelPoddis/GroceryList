package com.example.grocerylist

import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ReportFragment.Companion.reportFragment
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class NewListActivity: AppCompatActivity() {

    private val dbRef: DatabaseReference = FirebaseDatabase
        .getInstance()
        .getReference("listas")
    private lateinit var crud: Crud
    private lateinit var listaKey: String
    private lateinit var itemInflate: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_newlist)

        crud = Crud(this)

        val backBtn = findViewById<ImageButton>(R.id.backBtn)
        backBtn.setOnClickListener {
            finish()
        }

        listaKey = intent.getStringExtra("listaId") ?: ""
        val criarListaBtn = findViewById<Button>(R.id.createList)
        val campoNome = findViewById<EditText>(R.id.nameField)
        val addItemBtn = findViewById<Button>(R.id.addItemBtn)
        val linearContainer = findViewById<LinearLayout>(R.id.newItems)

        if (!listaKey.isEmpty()){
            criarListaBtn.visibility = View.GONE
            addItemBtn.visibility = View.VISIBLE
        }
        criarListaBtn.setOnClickListener {
            val nome = campoNome.text.toString().trim()
            if (nome.isEmpty()) {
                campoNome.error = this.getString(R.string.noNameError)
            } else {
                listaKey = crud.createLista(Lista(nome))

                criarListaBtn.visibility = View.GONE
                addItemBtn.visibility = View.VISIBLE
            }
        }

        addItemBtn.setOnClickListener {
            val nomeItem = EditText(this@NewListActivity).apply {
                hint = this@NewListActivity.getString(R.string.itemNameHint)
                inputType = android.text.InputType.TYPE_CLASS_TEXT
            }

            val amountItem = EditText(this@NewListActivity).apply {
                hint = this@NewListActivity.getString(R.string.itemAmountHint)
                inputType = android.text.InputType.TYPE_CLASS_NUMBER
            }

            val linear = LinearLayout(this@NewListActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                setVerticalGravity(Gravity.CENTER)
                setHorizontalGravity(Gravity.CENTER)
                addView(nomeItem)
                addView(amountItem)
            }

            AlertDialog.Builder(this@NewListActivity)
                .setTitle(this.getString(R.string.addItemTitle))
                .setMessage(this.getString(R.string.addItemMessage))
                .setView(linear)
                .setPositiveButton(this.getString(R.string.addItemBtn)) { _, _ ->
                    val novoItemNome = nomeItem.text.toString()
                    val novoAmountItem = amountItem.text.toString().toIntOrNull()

                    if (novoAmountItem == null || novoAmountItem < 0) {
                        amountItem.error = "Valor inválido!"
                        Toast.makeText(
                            this@NewListActivity,
                            this.getString(R.string.invalidValueOnAddItem),
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (novoItemNome.isEmpty()) {
                        nomeItem.error = "Valor inválido!"
                        Toast.makeText(
                            this@NewListActivity,
                            this.getString(R.string.invalidValueOnAddItem),
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        crud.createItem(Item(novoItemNome, novoAmountItem), listaKey)
                    }
                }
                .setNegativeButton(this.getString(R.string.negativeBtn), null)
                .show()
        }
        dbRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    linearContainer.removeAllViews()

                    for (lista in snapshot.children) {
                        val listaChave = lista.key
                        val listaInfo = lista.getValue(Lista::class.java)

                        if (listaChave != null && listaInfo != null) {
                            if(!listaKey.isEmpty() && listaKey == listaChave) {
                                campoNome.hint = listaInfo.name

                                for (item in listaInfo.items) {
                                    val itemKey = item.key
                                    val itemInfo = item.value

                                    itemInflate = layoutInflater.inflate(
                                        R.layout.activity_listasview,
                                        linearContainer,
                                        false
                                    )
                                    val productName =
                                        itemInflate.findViewById<TextView>(R.id.listaNome)
                                    productName.text = itemInfo.name

                                    val productAmount =
                                        itemInflate.findViewById<TextView>(R.id.qntdItem)
                                    productAmount.text = itemInfo.amount.toString()
                                    linearContainer.addView(itemInflate)

                                    val editarItem = itemInflate.findViewById<LinearLayout>(R.id.listaClicavel)
                                    editarItem.setOnClickListener {
                                        val amountItem = EditText(this@NewListActivity).apply {
                                            hint = itemInfo.amount.toString()
                                            inputType = android.text.InputType.TYPE_CLASS_NUMBER
                                        }

                                        AlertDialog.Builder(this@NewListActivity)
                                            .setTitle(this@NewListActivity.getString(R.string.editItemTitle))
                                            .setMessage(this@NewListActivity.getString(R.string.editItemMessage)+" ${itemInfo.name}")
                                            .setView(amountItem)
                                            .setPositiveButton(this@NewListActivity.getString(R.string.editItemBtn)) {_,_ ->
                                                val novoValor = amountItem.text.toString().toIntOrNull()
                                                if (novoValor == null || novoValor < 0){
                                                    Toast.makeText(this@NewListActivity,
                                                        this@NewListActivity.getString(R.string.invalidValueOnAddItem),
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                } else {
                                                    crud.updateItem(listaKey, itemKey, novoValor)
                                                }
                                            }
                                            .setNegativeButton(this@NewListActivity.getString(R.string.negativeBtn), null)
                                            .show()
                                    }

                                    val deleteItemBtn = itemInflate.findViewById<ImageButton>(R.id.deleteBtn)
                                    deleteItemBtn.setOnClickListener {
                                        AlertDialog.Builder(this@NewListActivity)
                                            .setTitle(this@NewListActivity.getString(R.string.deleteTitle))
                                            .setMessage("${itemInfo.name} - ${itemInfo.amount}")
                                            .setPositiveButton(this@NewListActivity.getString(R.string.positiveBtn)) {_,_ ->
                                                crud.deleteItem(listaKey, itemKey)
                                            }
                                            .setNegativeButton(this@NewListActivity.getString(R.string.negativeBtn), null)
                                            .show()
                                    }
                                }
                            }
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(
                        this@NewListActivity,
                        this@NewListActivity.getString(R.string.onItemsLoadFailure),
                        Toast.LENGTH_SHORT
                    )
                        .show()
                }
            })
    }
}