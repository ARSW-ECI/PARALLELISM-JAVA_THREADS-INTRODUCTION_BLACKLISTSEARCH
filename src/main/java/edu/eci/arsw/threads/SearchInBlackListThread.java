package edu.eci.arsw.threads;

public class SearchInBlackListThread extends Thread{

    private int apparitions;

    public SearchInBlackListThread(int apparitions){
        this.apparitions = 0;
    }

    @Override
    public void run () {

    }

    public int getApparitions() {
        return apparitions;
    }
}
