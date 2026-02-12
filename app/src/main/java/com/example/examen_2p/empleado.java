package com.example.examen_2p;

public class empleado {
    public String nombre;
    public double sueldoHora;
    public int horasDiarias;
    public int diasTrabajados;
    public double sueldoTotal;
    public double sueldoNeto;

    public empleado() {} // Necesario para Firebase

    public empleado(String nombre, double sueldoHora, int horasDiarias, int diasTrabajados, double sueldoTotal, double sueldoNeto) {
        this.nombre = nombre;
        this.sueldoHora = sueldoHora;
        this.horasDiarias = horasDiarias;
        this.diasTrabajados = diasTrabajados;
        this.sueldoTotal = sueldoTotal;
        this.sueldoNeto = sueldoNeto;
    }
}