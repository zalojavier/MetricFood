//package com.example.metricfood.ui

//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.example.metricfood.data.MetricFoodRepository
//import com.example.metricfood.model.Local
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.launch

//class MetricFoodViewModel : ViewModel() {
    //private val repository = MetricFoodRepository()

    //private val _locales = MutableStateFlow<List<Local>>(emptyList())
    //val locales: StateFlow<List<Local>> = _locales

    //un cargarLocales() {
        //iewModelScope.launch {
            //try {
                //val lista = repository.getLocales()
                //_locales.value = lista
            //} catch (e: Exception) {

            //}
        //}
    //}
//}