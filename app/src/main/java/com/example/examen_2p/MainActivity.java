package com.example.examen_2p;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

// Importaciones de Firebase
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MainActivity extends AppCompatActivity {

    private EditText etEmpleado, etSueldoHora, etHorasDiarias, etTotalDias;
    private TextView tvSueldoTotal, tvSueldoNeto, tvResultadosBD;
    private Button btnGrabar;
    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etEmpleado = findViewById(R.id.etEmpleado);
        etSueldoHora = findViewById(R.id.etSueldoHora);
        etHorasDiarias = findViewById(R.id.etHorasDiarias);
        etTotalDias = findViewById(R.id.etTotalDias);
        tvSueldoTotal = findViewById(R.id.tvSueldoTotal);
        tvSueldoNeto = findViewById(R.id.tvSueldoNeto);
        tvResultadosBD = findViewById(R.id.tvResultadosBD);
        btnGrabar = findViewById(R.id.btnGrabar);

        mDatabase = FirebaseDatabase.getInstance().getReference("Empleados");

        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                StringBuilder sb = new StringBuilder();
                sb.append(String.format("%-15s | %-10s | %-10s\n", "EMPLEADO", "TOTAL", "NETO"));
                sb.append("-------------------------------------------\n");

                for (DataSnapshot ds : snapshot.getChildren()) {
                    empleado emp = ds.getValue(empleado.class);
                    if (emp != null) {
                        String nombreCorto = emp.nombre.length() > 14 ? emp.nombre.substring(0, 12) + ".." : emp.nombre;
                        sb.append(String.format("%-15s | $%-9.2f | $%-9.2f\n",
                                nombreCorto,
                                emp.sueldoTotal,
                                emp.sueldoNeto));
                    }
                }
                tvResultadosBD.setText(sb.toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        btnGrabar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calcularYGrabar();
            }
        });
    }

    private void calcularYGrabar() {
        try {
            String nombre = etEmpleado.getText().toString();
            double sHora = Double.parseDouble(etSueldoHora.getText().toString());
            int hDiarias = Integer.parseInt(etHorasDiarias.getText().toString());
            int tDias = Integer.parseInt(etTotalDias.getText().toString());

            double sueldoTotal = sHora * hDiarias * tDias;
            double descuentoIESS = sueldoTotal * 0.0945;
            double sueldoNeto = sueldoTotal - descuentoIESS;

            tvSueldoTotal.setText(String.format("Sueldo total: $%.2f", sueldoTotal));
            tvSueldoNeto.setText(String.format("Sueldo Neto (IESS 9.45%%): $%.2f", sueldoNeto));

            empleado emp = new empleado(nombre, sHora, hDiarias, tDias, sueldoTotal, sueldoNeto);

            mDatabase.push().setValue(emp).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Datos guardados correctamente", Toast.LENGTH_SHORT).show();
                    limpiarCampos();
                } else {
                    Toast.makeText(MainActivity.this, "Error al guardar", Toast.LENGTH_SHORT).show();
                }
            });

        } catch (Exception e) {
            Toast.makeText(this, "Por favor, llene todos los campos", Toast.LENGTH_SHORT).show();
        }
    }

    private void limpiarCampos() {
        etEmpleado.setText("");
        etSueldoHora.setText("");
        etHorasDiarias.setText("");
        etTotalDias.setText("");
        tvSueldoTotal.setText("Sueldo total: $0.00");
        tvSueldoNeto.setText("Sueldo Neto (IESS 9.45%): $0.00");
    }
}