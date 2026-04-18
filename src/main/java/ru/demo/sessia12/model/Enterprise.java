package ru.demo.sessia12.model;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@Table(name = "enterprises")
public class Enterprise implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int numberpp;

    @Column(name = "code")
    private int code;

    @Column(name = "name", length = 15)
    private String name;

    @Column(name = "energy_amount")
    private int energyAmount;

    @Column(name = "payment_month")
    private int paymentMonth;

    public Enterprise() {}

    public Enterprise(int code, String name, int energyAmount, int paymentMonth) {
        this.code = code;
        this.name = name;
        this.energyAmount = energyAmount;
        this.paymentMonth = paymentMonth;
    }

    public String getId() { return String.valueOf(numberpp); }
    public void setId(int id) { this.numberpp = id; }

    public int getCode() { return code; }
    public void setCode(int code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getEnergyAmount() { return energyAmount; }
    public void setEnergyAmount(int energyAmount) { this.energyAmount = energyAmount; }

    public int getPaymentMonth() { return paymentMonth; }
    public void setPaymentMonth(int paymentMonth) { this.paymentMonth = paymentMonth; }
}