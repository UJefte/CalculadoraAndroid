package com.example.calculadora;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.DecimalFormat;

public class Calculadora extends Activity implements View.OnClickListener {
    private TextView tvResultado, tvHistorial;
    private String operador = "";
    private double primerValor = Double.NaN;
    private boolean esNuevoNumero = true;
    private final DecimalFormat formato = new DecimalFormat("###.#######");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Contenedor principal estilo "Dark Mode"
        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setBackgroundColor(Color.BLACK);
        raiz.setPadding(30, 50, 30, 30);
        raiz.setGravity(Gravity.BOTTOM);

        // Historial (operación pequeña arriba)
        tvHistorial = new TextView(this);
        tvHistorial.setTextColor(Color.parseColor("#8E8E93"));
        tvHistorial.setTextSize(24);
        tvHistorial.setGravity(Gravity.END);
        tvHistorial.setPadding(0, 0, 20, 0);
        raiz.addView(tvHistorial);

        // Pantalla de resultado principal
        tvResultado = new TextView(this);
        tvResultado.setTextColor(Color.WHITE);
        tvResultado.setTextSize(70);
        tvResultado.setGravity(Gravity.END);
        tvResultado.setPadding(0, 0, 20, 40);
        tvResultado.setText("0");
        tvResultado.setLines(1);
        raiz.addView(tvResultado);

        // Definición de botones (Fila por fila)
        String[][] botones = {
                {"C", "DEL", "%", "÷"},
                {"7", "8", "9", "×"},
                {"4", "5", "6", "−"},
                {"1", "2", "3", "+"},
                {"0", ".", "="}
        };

        for (String[] fila : botones) {
            LinearLayout layoutFila = new LinearLayout(this);
            layoutFila.setOrientation(LinearLayout.HORIZONTAL);
            layoutFila.setWeightSum(4);
            
            for (String texto : fila) {
                Button btn = crearBoton(texto);
                LinearLayout.LayoutParams p;
                
                // El botón "0" ocupa el doble de ancho
                if (texto.equals("0")) {
                    p = new LinearLayout.LayoutParams(0, 220, 2);
                } else {
                    p = new LinearLayout.LayoutParams(0, 220, 1);
                }
                p.setMargins(12, 12, 12, 12);
                layoutFila.addView(btn, p);
            }
            raiz.addView(layoutFila);
        }

        setContentView(raiz);
    }

    private Button crearBoton(String texto) {
        Button btn = new Button(this);
        btn.setText(texto);
        btn.setTextSize(28);
        btn.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        btn.setTextColor(Color.WHITE);
        btn.setAllCaps(false);
        
        // Colores según el tipo de botón
        int colorFondo;
        if (texto.matches("[0-9.]")) {
            colorFondo = Color.parseColor("#333333"); // Gris oscuro para números
        } else if (texto.matches("[÷×−+=]")) {
            colorFondo = Color.parseColor("#FF9F0A"); // Naranja para operadores
        } else {
            colorFondo = Color.parseColor("#A5A5A5"); // Gris claro para funciones
            btn.setTextColor(Color.BLACK);
        }

        // Diseño redondeado
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(1000); // Muy redondeado
        shape.setColor(colorFondo);
        btn.setBackground(shape);
        
        btn.setOnClickListener(this);
        return btn;
    }

    @Override
    public void onClick(View v) {
        String btnTexto = ((Button) v).getText().toString();

        if (btnTexto.matches("[0-9]")) {
            pulsarNumero(btnTexto);
        } else if (btnTexto.equals(".")) {
            pulsarPunto();
        } else if (btnTexto.equals("C")) {
            limpiar();
        } else if (btnTexto.equals("DEL")) {
            borrarUltimo();
        } else if (btnTexto.matches("[÷×−+]")) {
            prepararOperacion(btnTexto);
        } else if (btnTexto.equals("=")) {
            calcularFinal();
        } else if (btnTexto.equals("%")) {
            porcentaje();
        }
    }

    private void pulsarNumero(String n) {
        if (esNuevoNumero || tvResultado.getText().toString().equals("0")) {
            tvResultado.setText(n);
            esNuevoNumero = false;
        } else {
            tvResultado.append(n);
        }
    }

    private void pulsarPunto() {
        if (esNuevoNumero) {
            tvResultado.setText("0.");
            esNuevoNumero = false;
        } else if (!tvResultado.getText().toString().contains(".")) {
            tvResultado.append(".");
        }
    }

    private void prepararOperacion(String op) {
        double valorActual = Double.parseDouble(tvResultado.getText().toString());
        
        if (!Double.isNaN(primerValor) && !esNuevoNumero) {
            ejecutarCalculo(valorActual);
            primerValor = Double.parseDouble(tvResultado.getText().toString());
        } else {
            primerValor = valorActual;
        }
        
        operador = op;
        tvHistorial.setText(formato.format(primerValor) + " " + operador);
        esNuevoNumero = true;
    }

    private void ejecutarCalculo(double segundoValor) {
        double resultado = 0;
        switch (operador) {
            case "+": resultado = primerValor + segundoValor; break;
            case "−": resultado = primerValor - segundoValor; break;
            case "×": resultado = primerValor * segundoValor; break;
            case "÷": 
                if (segundoValor != 0) resultado = primerValor / segundoValor;
                else {
                    tvResultado.setText("Error");
                    primerValor = Double.NaN;
                    esNuevoNumero = true;
                    return;
                }
                break;
        }
        tvResultado.setText(formato.format(resultado));
    }

    private void calcularFinal() {
        if (Double.isNaN(primerValor) || operador.isEmpty()) return;
        double segundoValor = Double.parseDouble(tvResultado.getText().toString());
        
        tvHistorial.setText(formato.format(primerValor) + " " + operador + " " + formato.format(segundoValor) + " =");
        ejecutarCalculo(segundoValor);
        
        primerValor = Double.NaN;
        operador = "";
        esNuevoNumero = true;
    }

    private void limpiar() {
        tvResultado.setText("0");
        tvHistorial.setText("");
        primerValor = Double.NaN;
        operador = "";
        esNuevoNumero = true;
    }

    private void borrarUltimo() {
        String actual = tvResultado.getText().toString();
        if (actual.length() > 1) {
            tvResultado.setText(actual.substring(0, actual.length() - 1));
        } else {
            tvResultado.setText("0");
            esNuevoNumero = true;
        }
    }

    private void porcentaje() {
        double val = Double.parseDouble(tvResultado.getText().toString());
        tvResultado.setText(formato.format(val / 100));
        esNuevoNumero = true;
    }
}
