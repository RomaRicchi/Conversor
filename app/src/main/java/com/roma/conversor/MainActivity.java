package com.roma.conversor;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.roma.conversor.databinding.ActivityMainBinding;

import java.util.Optional;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private ConversorViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Inicializamos el ViewModel con el nuevo nombre
        viewModel = new ViewModelProvider(this).get(ConversorViewModel.class);

        configurarObservadores();
        configurarListeners();
    }

    private void configurarObservadores() {
        // Observamos los textos (Dolares, Euros y Tipo de Cambio)
        viewModel.getDolares().observe(this, binding.etDollars::setText);
        viewModel.getEuros().observe(this, binding.etEuros::setText);
        viewModel.getTipoCambio().observe(this, binding.etExchangeRate::setText);

        // Observamos la habilitacion de los campos
        viewModel.getDolaresHabilitado().observe(this, binding.etDollars::setEnabled);
        viewModel.getEurosHabilitado().observe(this, binding.etEuros::setEnabled);

        // Observamos el estado de la UI (Cargando, Error, Exito)
        viewModel.getEstado().observe(this, estado -> 
            Optional.ofNullable(estado).ifPresent(e -> 
                Toast.makeText(getApplicationContext(), e.getMensaje(), Toast.LENGTH_SHORT).show()
            )
        );

        // Observamos que RadioButton debe estar marcado
        viewModel.getIdRadioButtonSeleccionado().observe(this, binding.rgConversionType::check);
    }

    private void configurarListeners() {
        // Boton para actualizar el tipo de cambio
        binding.btnChangeRate.setOnClickListener(v -> 
            viewModel.actualizarTipoCambio(binding.etExchangeRate.getText().toString())
        );

        // Cambio de tipo de conversion (Dolares a Euros o viceversa)
        binding.rgConversionType.setOnCheckedChangeListener((group, checkedId) -> 
            viewModel.alCambiarTipoConversion(checkedId)
        );

        // Boton principal de conversion
        binding.btnConvert.setOnClickListener(v -> 
            viewModel.convertir(
                    binding.etDollars.getText().toString(),
                    binding.etEuros.getText().toString()
            )
        );
    }
}
