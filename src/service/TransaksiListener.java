/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;
import model.Transaksi;

/**
 *
 * @author Arueza
 */
public interface TransaksiListener {
    void onTransaksiSaved(Transaksi transaksi);
    void onTransaksiUpdated(Transaksi t, int row);
}