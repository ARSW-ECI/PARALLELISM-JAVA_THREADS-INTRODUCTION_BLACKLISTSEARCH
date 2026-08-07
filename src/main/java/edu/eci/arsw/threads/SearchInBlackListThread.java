package edu.eci.arsw.threads;

import edu.eci.arsw.spamkeywordsdatasource.HostBlacklistsDataSourceFacade;

import java.util.LinkedList;
import java.util.List;

public class SearchInBlackListThread extends Thread {

    private final int start;
    private final int end;
    private final String ip;
    private final HostBlacklistsDataSourceFacade facade;

    private final List<Integer> blackLists;
    private int checkedServers;

    public SearchInBlackListThread(int start, int end, String ip,
                                   HostBlacklistsDataSourceFacade facade) {

        this.start = start;
        this.end = end;
        this.ip = ip;
        this.facade = facade;
        this.blackLists = new LinkedList<>();
    }

    @Override
    public void run() {

        for (int i = start; i < end; i++) {

            checkedServers++;
            if (facade.isInBlackListServer(i, ip)) {
                blackLists.add(i);
            }

        }

    }

    public List<Integer> getBlackLists() {
        return blackLists;
    }

    public int getApparitions() {
        return blackLists.size();
    }

    public int getCheckedServers() {
        return checkedServers;
    }

}
