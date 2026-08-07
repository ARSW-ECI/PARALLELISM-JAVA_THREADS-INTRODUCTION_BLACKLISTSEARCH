/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.eci.arsw.threads;

/**
 *
 * @author hcadavid
 */
public class CountThread extends Thread{
    private int limite1;
    private int limite2;
    public CountThread (int limite1, int limite2) {
        this.limite1 = limite1;
        this.limite2 = limite2;
    }
    @Override
    public void run () {
        for (int i = limite1; i <= limite2; i++) {
            System.out.print(i+" ");
        }
    }
    
}
