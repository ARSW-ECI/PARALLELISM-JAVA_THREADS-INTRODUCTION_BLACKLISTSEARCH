/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package edu.eci.arsw.blacklistvalidator;

import java.io.IOException;

/**
 *
 * @author hcadavid
 */
public class Main {
    
    public static void main(String a[]){
        if (a.length != 1) {
            printUsage();
            return;
        }

        try {
            int threadCount = resolveThreadCount(a[0]);
            new BlacklistPerformanceBenchmark().run(threadCount);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            printUsage();
        }
    }

    private static int resolveThreadCount(String argument) {
        int availableProcessors = Runtime.getRuntime().availableProcessors();
        String normalized = argument.trim().toLowerCase();

        if ("cores".equals(normalized)) {
            return availableProcessors;
        }
        if ("double".equals(normalized)) {
            return availableProcessors * 2;
        }

        int threadCount = Integer.parseInt(normalized);
        if (threadCount <= 0) {
            throw new IllegalArgumentException("The number of threads must be greater than zero");
        }
        return threadCount;
    }

    private static void printUsage() {
        int availableProcessors = Runtime.getRuntime().availableProcessors();
        System.out.println("Usage:");
        System.out.println("  java ... edu.eci.arsw.blacklistvalidator.Main 1");
        System.out.println("  java ... edu.eci.arsw.blacklistvalidator.Main cores");
        System.out.println("  java ... edu.eci.arsw.blacklistvalidator.Main double");
        System.out.println("  java ... edu.eci.arsw.blacklistvalidator.Main 50");
        System.out.println("  java ... edu.eci.arsw.blacklistvalidator.Main 100");
        System.out.println("Current available processors: " + availableProcessors);
    }
    
}
