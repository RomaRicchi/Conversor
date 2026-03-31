package com.roma.conversor;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.Locale;

public class ConversorViewModel extends ViewModel {

    // Datos de la interfaz
    private final MutableLiveData<String> dolares = new MutableLiveData<>("");
    private final MutableLiveData<String> euros = new MutableLiveData<>("");
    private final MutableLiveData<String> tipoCambio = new MutableLiveData<>("1.0");
    
    // Estados de habilitacion
    private final MutableLiveData<Boolean> dolaresHabilitado = new MutableLiveData<>(true);
    private final MutableLiveData<Boolean> eurosHabilitado = new MutableLiveData<>(false);
    
    // Estado de la UI
    private final MutableLiveData<EstadoUI> estado = new MutableLiveData<>();
    
    // ID del RadioButton seleccionado
    private final MutableLiveData<Integer> idRadioButtonSeleccionado = new MutableLiveData<>(R.id.rbToEuros);

    private final ConversorModelo modelo = new ConversorModelo(1.0);
    private int idActual = R.id.rbToEuros;

    public LiveData<String> getDolares() { return dolares; }
    public LiveData<String> getEuros() { return euros; }
    public LiveData<String> getTipoCambio() { return tipoCambio; }
    public LiveData<Boolean> getDolaresHabilitado() { return dolaresHabilitado; }
    public LiveData<Boolean> getEurosHabilitado() { return eurosHabilitado; }
    public LiveData<EstadoUI> getEstado() { return estado; }
    public LiveData<Integer> getIdRadioButtonSeleccionado() { return idRadioButtonSeleccionado; }

    public void alCambiarTipoConversion(int id) {
        this.idActual = id;
        idRadioButtonSeleccionado.setValue(id);
        
        // Logica de habilitacion
        if (id == R.id.rbToDollars) {
            dolaresHabilitado.setValue(false);
            eurosHabilitado.setValue(true);
        } else {
            dolaresHabilitado.setValue(true);
            eurosHabilitado.setValue(false);
        }
        
        // Limpiamos campos
        dolares.setValue("");
        euros.setValue("");
    }

    public void actualizarTipoCambio(String valor) {
        estado.setValue(new EstadoCargando());
        try {
            double rate = Double.parseDouble(valor);
            if (rate <= 0) {
                estado.setValue(new EstadoError("El tipo de cambio debe ser mayor a 0"));
                return;
            }
            modelo.setTipoDeCambio(rate);
            tipoCambio.setValue(valor);
            estado.setValue(new EstadoExito("Tipo de cambio actualizado"));
        } catch (NumberFormatException e) {
            estado.setValue(new EstadoError("Valor de cambio invalido"));
        }
    }

    public void convertir(String textoDolares, String textoEuros) {
        estado.setValue(new EstadoCargando());
        try {
            double rate = Double.parseDouble(tipoCambio.getValue());
            modelo.setTipoDeCambio(rate);

            if (idActual == R.id.rbToDollars) {
                if (textoEuros.isEmpty()) {
                    estado.setValue(new EstadoError("Ingrese valor en Euros"));
                    return;
                }
                double e = Double.parseDouble(textoEuros);
                double d = modelo.convertirADolares(e);
                dolares.setValue(String.format(Locale.US, "%.2f", d));
            } else {
                if (textoDolares.isEmpty()) {
                    estado.setValue(new EstadoError("Ingrese valor en Dolares"));
                    return;
                }
                double d = Double.parseDouble(textoDolares);
                double e = modelo.convertirAEuros(d);
                euros.setValue(String.format(Locale.US, "%.2f", e));
            }
            estado.setValue(new EstadoExito("Conversion realizada"));
        } catch (NumberFormatException e) {
            estado.setValue(new EstadoError("Valor numerico invalido"));
        }
    }
}
