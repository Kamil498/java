package com.example.expenseplanner;

public class ExpenseData {

    private double restoration;
    private double personal;
    private double power;
    private double car;
    private double casino;
    private double saving;

    public ExpenseData() {
        this.restoration = 0.0;
        this.personal = 0.0;
        this.power = 0.0;
        this.car = 0.0;
        this.casino = 0.0;
        this.saving = 0.0;
    }

    // Gettery i settery
    public double getRestoration() { return restoration; }
    public void setRestoration(double restoration) { this.restoration = restoration; }

    public double getPersonal() { return personal; }
    public void setPersonal(double personal) { this.personal = personal; }

    public double getPower() { return power; }
    public void setPower(double power) { this.power = power; }

    public double getCar() { return car; }
    public void setCar(double car) { this.car = car; }

    public double getCasino() { return casino; }
    public void setCasino(double casino) { this.casino = casino; }

    public double getSaving() { return saving; }
    public void setSaving(double saving) { this.saving = saving; }
}