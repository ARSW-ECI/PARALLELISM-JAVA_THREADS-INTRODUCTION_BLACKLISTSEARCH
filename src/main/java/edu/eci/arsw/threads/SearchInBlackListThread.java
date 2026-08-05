package edu.eci.arsw.threads;

import edu.eci.arsw.spamkeywordsdatasource.HostBlacklistsDataSourceFacade;
import java.util.ArrayList;
import java.util.List;

public class SearchInBlackListThread extends Thread{

    private List<Integer> apparitions;
    private int start;
    private int end;
    private String ip;

    public SearchInBlackListThread(int start, int end, String ip){
        this.start = start;
        this.end = end;
        this.ip = ip;
        this.apparitions = new ArrayList<Integer>();
    }

    @Override
    public void run () {
        HostBlacklistsDataSourceFacade skds = HostBlacklistsDataSourceFacade.getInstance();

        for (int i = start; i < end; i++) {

            if (skds.isInBlackListServer(i, ip)){

                apparitions.add(i);
            }
        }

    }

    public List<Integer> getApparitions() {
        return apparitions;
    }
}
