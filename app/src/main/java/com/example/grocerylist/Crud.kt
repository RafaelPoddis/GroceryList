package com.example.grocerylist

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import androidx.appcompat.app.AlertDialog

class Crud(private val context: Context) {

    private val dbRef: DatabaseReference = FirebaseDatabase
        .getInstance()
        .getReference("listas")

    private lateinit var itemView: View
    private var listasSalvas = emptyList<ListaComID>()

    // Cria a lista no firebase
    fun createLista(lista: Lista): String {
        val key = dbRef.push()

        key.setValue(lista)
            .addOnSuccessListener {
                Toast.makeText(
                    context,
                    context.getString(R.string.listCreateSuccess),
                    Toast.LENGTH_SHORT)
                    .show()
            }
            .addOnFailureListener {
                Log.e("Firebase", "Deu um erro aí!")
                Toast.makeText(
                    context,
                    context.getString(R.string.listCreateFailure),
                    Toast.LENGTH_SHORT
                ).show()
            }

        return key.key!!
    }

    fun createItem(item: Item, listaKey: String) {
        dbRef.child("${listaKey}/items")
            .push()
            .setValue(item)
            .addOnSuccessListener {
                Toast.makeText(
                    context,
                    context.getString(R.string.itemCreateSuccess),
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener {
                Log.e("Firebase", "Deu ruim no item")
                Toast.makeText(
                    context,
                    context.getString(R.string.itemCreateFailure),
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    fun updateItem(listaId: String, itemId: String, novoValor: Int){
        dbRef.child("${listaId}/items/${itemId}/amount")
            .setValue(novoValor)
            .addOnSuccessListener {
                Toast.makeText(
                    context,
                    context.getString(R.string.itemUpdateSuccess),
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener {
                Toast.makeText(
                    context,
                    context.getString(R.string.itemUpdateFailure),
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    fun deleteItem(listaId: String, itemId: String) {
        val itemsRef = dbRef.child("${listaId}/items/${itemId}")
        itemsRef.removeValue()
            .addOnSuccessListener {
                Toast.makeText(
                    context,
                    context.getString(R.string.itemDeleteSuccess),
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener {
                Log.e("Firebase", "Excluir item firebase")
                Toast.makeText(
                    context,
                    context.getString(R.string.itemDeleteFailure),
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
    fun printListas(listsView: LinearLayout) {
        for (item in listasSalvas){
            itemView = LayoutInflater.from(context).inflate(
                R.layout.activity_listasview,
                listsView,
                false
            )

            val nomeText = itemView.findViewById<TextView>(R.id.listaNome)
            nomeText.text = item.lista.name

            val amountText = itemView.findViewById<TextView>(R.id.qntdItem)
            amountText.text = context.getString(R.string.defaultItemQntd, item.lista.items.size)

            val verLista = itemView.findViewById<LinearLayout>(R.id.listaClicavel)
            verLista.setOnClickListener {
                val intent = Intent(context, NewListActivity::class.java)
                intent.putExtra("listaId", item.id)
                context.startActivity(intent)
            }

            val deletarListaBtn = itemView.findViewById<ImageButton>(R.id.deleteBtn)
            deletarListaBtn.setOnClickListener {
                AlertDialog.Builder(context)
                    .setTitle(context.getString(R.string.deleteTitle))
                    .setMessage(context.getString(R.string.listDeleteMessage, item.lista.name, item.lista.items.size))
                    .setPositiveButton(context.getString(R.string.positiveBtn)) {_,_ ->
                        dbRef.child(item.id)
                            .removeValue()
                            .addOnSuccessListener {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.listDeleteSuccess),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.listDeleteFailure),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    }
                    .setNegativeButton(context.getString(R.string.negativeBtn), null)
                    .show()
            }
            listsView.addView(itemView)
        }
    }

    fun carregarListas(listsView: LinearLayout) {
        dbRef.addValueEventListener(object: ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                Log.d("Firebase UP", "Deu bom a principio")
                val listas = mutableListOf<ListaComID>()

                for (item in snapshot.children) {
                    val id = item.key
                    val lista = item.getValue(Lista::class.java)

                    if (id != null && lista != null) {
                        listas.add(
                            ListaComID(id, lista)
                        )
                    }
                }
                listasSalvas = listas

                listsView.removeAllViews()
                val texto = TextView(context)
                if (listas.isEmpty()){
                    texto.text = context.getString(R.string.noListsText)
                    listsView.addView(texto)
                } else {
                    printListas(listsView)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("Firebase", "Deu ruim")
                Toast.makeText(
                    context,
                    context.getString(R.string.onListsLoadFailure),
                    Toast.LENGTH_SHORT
                ).show()
            }

        })
    }
}