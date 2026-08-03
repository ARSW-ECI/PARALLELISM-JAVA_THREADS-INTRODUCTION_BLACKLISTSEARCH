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
public class CountThreadsMain {
    
    public static void main(String a[]){
        CountThread h1 = new CountThread(0,99);
        h1.start();
        CountThread h2 = new CountThread(99,199);
        h2.start();
        CountThread h3 = new CountThread(199,299);
        h3.start();
    }
    
}
