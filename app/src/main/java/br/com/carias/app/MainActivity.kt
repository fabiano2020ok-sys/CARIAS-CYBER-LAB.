package br.com.carias.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import java.net.InetAddress
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var dominio: EditText
    private lateinit var resultado: TextView
    private lateinit var historicoTexto: TextView
    private val historico = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val fundo = Color.rgb(7, 17, 13)
        val verde = Color.rgb(54, 245, 139)
        val branco = Color.WHITE

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(24, 35, 24, 24)
        layout.setBackgroundColor(fundo)

        val titulo = TextView(this)
        titulo.text = "CARIAS CYBER LAB"
        titulo.textSize = 27f
        titulo.setTextColor(verde)
        titulo.gravity = Gravity.CENTER
        layout.addView(titulo)

        val subtitulo = TextView(this)
        subtitulo.text = "CENTRAL DE SEGURANÇA DIGITAL"
        subtitulo.textSize = 13f
        subtitulo.setTextColor(branco)
        subtitulo.gravity = Gravity.CENTER
        layout.addView(subtitulo)

        val espaco = TextView(this)
        espaco.text = "\nCONSULTA DNS"
        espaco.textSize = 19f
        espaco.setTextColor(verde)
        layout.addView(espaco)

        dominio = EditText(this)
        dominio.hint = "Digite um domínio"
        dominio.setSingleLine(true)
        dominio.setTextColor(branco)
        dominio.setHintTextColor(Color.GRAY)
        layout.addView(dominio)

        val consultar = Button(this)
        consultar.text = "CONSULTAR DOMÍNIO"
        layout.addView(consultar)

        resultado = TextView(this)
        resultado.text = "Aguardando consulta..."
        resultado.textSize = 16f
        resultado.setTextColor(verde)
        resultado.setPadding(0, 20, 0, 20)
        layout.addView(resultado)

        val tituloHistorico = TextView(this)
        tituloHistorico.text = "HISTÓRICO DNS"
        tituloHistorico.textSize = 19f
        tituloHistorico.setTextColor(verde)
        layout.addView(tituloHistorico)

        historicoTexto = TextView(this)
        historicoTexto.text = "Nenhuma consulta realizada."
        historicoTexto.setTextColor(branco)
        layout.addView(historicoTexto)

        val limpar = Button(this)
        limpar.text = "LIMPAR HISTÓRICO"
        layout.addView(limpar)

        val rodape = TextView(this)
        rodape.text = "\nCARIAS SECURITY\nLaboratório educativo de segurança digital."
        rodape.setTextColor(Color.LTGRAY)
        rodape.gravity = Gravity.CENTER
        layout.addView(rodape)

        val rolagem = ScrollView(this)
        rolagem.addView(layout)
        setContentView(rolagem)

        consultar.setOnClickListener {
            consultarDns()
        }

        limpar.setOnClickListener {
            historico.clear()
            atualizarHistorico()
            resultado.text = "Histórico apagado."
        }
    }

    private fun consultarDns() {
        val nome = dominio.text.toString().trim()

        if (nome.isEmpty()) {
            resultado.text = "Digite um domínio."
            return
        }

        resultado.text = "Consultando..."

        Thread {
            val mensagem = try {
                val ip = InetAddress.getByName(nome).hostAddress
                val hora = SimpleDateFormat(
                    "dd/MM/yyyy HH:mm",
                    Locale.getDefault()
                ).format(Date())

                "Domínio: $nome\nIP: $ip\nHora: $hora"
            } catch (e: Exception) {
                "Não foi possível localizar o domínio."
            }

            runOnUiThread {
                resultado.text = mensagem

                if (mensagem.startsWith("Domínio:")) {
                    historico.add(0, mensagem)
                    while (historico.size > 10) {
                        historico.removeAt(historico.size - 1)
                    }
                    atualizarHistorico()
                }
            }
        }.start()
    }

    private fun atualizarHistorico() {
        historicoTexto.text =
            if (historico.isEmpty()) {
                "Nenhuma consulta realizada."
            } else {
                historico.joinToString("\n\n")
            }
    }
}
